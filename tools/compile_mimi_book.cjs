// Import the approved offline reader. The book is laid out live, never exported as individual page textures.
const { chromium } = require('playwright')
const fs = require('node:fs')
const assert = require('node:assert/strict')
const out = 'common/src/main/resources/assets/astral_dice/mimi/'
const [html, font, license] = process.argv.slice(2)
if (!html || Boolean(font) !== Boolean(license)) throw Error('Expected reader HTML and optionally both TTF and OFL.txt')

async function compile() {
  const browser = await chromium.launch({ executablePath: process.env.CHROME_BIN, args: ['--disable-gpu'] })
  try {
    const page = await browser.newPage()
    await page.route('**/*', r => r.abort())
    const source = fs.readFileSync(html, 'utf8').replace('root.reader={', 'root.reader={base,')
    await page.setContent(source)
    await page.waitForFunction(() => document.querySelector('#mi-volume').reader)
    const { manuscript, sheet, paper } = await page.evaluate(() => {
      const { data, base, imgs } = document.querySelector('#mi-volume').reader
      const { chapters, status } = data
      const keys = new Set(['mimi_sign','star','party_terminal','starlight','gui/token',
        'mob_effect/healing','mob_effect/marked','mob_effect/charge'])
      for (const h of chapters) {
        keys.add(h.cover)
        for (const r of h.rows) {
          for (const k of [r.ico, r.actor, r.large]) keys.add(k)
          for (const list of [r.grid, r.supply, r.stages]) for (const [, k] of list || []) keys.add(k)
          for (const k of ['target','local','excel','stable']) delete r[k]
        }
      }
      for (const s of status) {
        keys.add(s.ico)
        delete s.target
      }
      for (const k of Object.keys(imgs)) if (k.startsWith('vanilla/')) keys.add(k)
      const atlas = document.createElement('canvas')
      atlas.width = atlas.height = 2048
      const g = atlas.getContext('2d', { willReadFrequently: true })
      const sprites = {}
      let x=0, y=0, line=0
      const pictures = [...keys].filter(Boolean).sort().map(key => {
        const image = imgs[key]
        if (!image) throw Error('Missing '+key)
        const w=image.width, h=Math.min(w, image.height) // first frame of animated items
        return { key, image, w, h }
      }).sort((a,b) => b.h-a.h)
      for (const { key, image, w, h } of pictures) {
        if (x+w>atlas.width) { x=0; y+=line; line=0 }
        if (w>atlas.width || y+h>atlas.height) throw Error('Atlas overflow: '+key)
        g.drawImage(image, 0,0,w,h, x,y,w,h)
        // Store visible bounds. Transparent padding differs between stock and shop assets.
        const pixels=g.getImageData(x,y,w,h).data
        let l=w,t=h,r=-1,b=-1
        for (let j=0;j<h;j++) for(let i=0;i<w;i++) if (pixels[(j*w+i)*4+3]>0) {
          l=Math.min(l,i); r=Math.max(r,i); t=Math.min(t,j); b=Math.max(b,j)
        }
        if (r<0) throw Error('Empty '+key)
        sprites[key]=[x+l,y+t,r-l+1,b-t+1]
        x+=w; line=Math.max(line,h)
      }
      const cropped=document.createElement('canvas')
      cropped.width=atlas.width; cropped.height=y+line
      cropped.getContext('2d').drawImage(atlas,0,0)
      return { manuscript:{chapters,status,sprites}, sheet:cropped.toDataURL(), paper:base.toDataURL() }
    })
    const rows = manuscript.chapters.flatMap(h=>h.rows)
    assert.equal(rows.length,454)
    assert.equal(manuscript.status.length,94)
    assert.equal(rows.filter(r=>r.grid).length,66)
    rows.forEach((r,i)=>assert.equal(r.page,i*2+1))
    fs.mkdirSync(out,{recursive:true})
    for (const [k,v] of Object.entries({sheet,paper})) fs.writeFileSync(out+k+'.png',Buffer.from(v.split(',')[1],'base64'))
    fs.writeFileSync(out+'content.json',JSON.stringify(manuscript,null,2)+'\n')
    // The in-game subset also covers glyphs missing from the original offline reader.
    if (font) {
      fs.copyFileSync(font,out+'reader.ttf')
      fs.writeFileSync(out+'OFL.txt',fs.readFileSync(license,'utf8').trimEnd()+'\n')
    }
    console.log(rows.length,'spreads,',manuscript.status.length,'states,',Object.keys(manuscript.sprites).length,'illustrations')
  } finally {
    await browser.close()
  }
}
compile().catch(e=>{ console.error(e); process.exitCode=1 })
