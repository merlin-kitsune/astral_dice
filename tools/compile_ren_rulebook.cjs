// Compile the approved, self-contained reader into Patchouli image pages.
// NODE_PATH must include playwright. Pass the offline HTML as the only argument.
let pw;
try {
    pw = require("playwright-core");
} catch {
    pw = require("playwright");
}
const { chromium } = pw;
const fs = require("node:fs");
const path = require("node:path");
const assert = require("node:assert/strict");
const { execFileSync } = require("node:child_process");
const assets = path.resolve(__dirname, "../common/src/main/resources/assets/astral_dice");
const book = path.join(assets, "patchouli_books/astral_guide/zh_cn");
const art = path.join(assets, "textures/gui/ren");
const more = ["想查立牌、卡牌和筹码？", "翻翻《米米的设计稿》吧！"];
function write(name, obj) {
    const file = path.join(book, name + ".json");
    fs.mkdirSync(path.dirname(file), {recursive:true});
    fs.writeFileSync(file, JSON.stringify(obj, null, 2) + "\n");
}

// The suffix is baked into the page, so reflow it with the keycap at export time.
function bindingLine(value, x, y, size, color, limit, styled) {
    const parts = /^([^HJ]*?)\b([HJ])\b(.*)$/.exec(value);
    if (!parts) return false;
    const [,before,key,after] = parts;
    const wide = globalThis.wideKeys?.includes(key);
    const w = size === 36 ? (wide ? 124 : 44) : (wide ? 108 : 32);
    const h = size === 36 ? 36 : 28;
    c.save();
    c.font = size + 'px RenPixel, "Microsoft YaHei",sans-serif';
    const prefix = c.measureText(before).width;
    const width = prefix + w + c.measureText(after).width;
    c.translate(x,y);
    if (width > limit) c.scale(limit / width,1);
    const print = (s,at) => styled ? rich(s,at,0,color) : text(s,at,0,size,color);
    if (before) print(before,0);
    edge(prefix,-h/2,w,h,'#d9a978',3);
    edge(prefix+2,2-h/2,w-4,h-4,'#ffedc7',2);
    hot(prefix,-h/2,w,h,key === 'H' ? '{cards}' : '{skill}');
    if (after) print(after,prefix+w);
    c.restore();
    return true;
}

// Called immediately after the locked half of the before/after illustration is drawn.
function lockedCaption(x, y) {
    if (!actual) return;
    const icon = links.at(-1);
    if (icon?.title !== labels.medkit_complete_chip) throw Error("Missing locked chip icon");
    icon.title = "{locked_chip_icon}";
    hot(x-72,y-16,144,32,"{locked_chip}");
}

function readingTip() {
    edge(3, 692, 554, 91, "#f7e5cf");
    c.drawImage(globalThis.mimiBook, 12, 701, 72, 72);
    hot(12, 701, 72, 72, "{mimi_design}");
    text(globalThis.more[0], 96, 720, 24, ink, "left", 448);
    text(globalThis.more[1], 96, 753, 24, teal, "left", 448);
}

function adaptReader(source) {
    return source
        .replace("ruled(398);", "ruled(382);readingTip();")
        .replace("yy=444+j*59", "yy=412+j*50")
        .replace("edge(3,yy-25,554,49,", "edge(3,yy-23,554,45,")
        .replace("hot(1,yy-28,556,56,", "hot(1,yy-24,556,48,")
        .replace('function text(s,', readingTip.toString() + '\n' + bindingLine.toString() + '\n' + lockedCaption.toString() + '\nfunction text(s,')
        .replace("text('░▒▓░▒',118,m+49,24,'#845660','center')", "lockedCaption(118,m+49)")
        .replace("练怪力乱神的主动和被动", "练怪力乱神的主被动")
        .replace("text(hint,350,yy,24,note,'left',211)",
            "if(c.measureText(hint).width>217)throw Error('Commission too wide: '+hint);text(hint,344,yy,24,note)")
        .replace("lim=1000){", "lim=1000){if(bindingLine(s,x,y,sz,color,lim,false))return;")
        .replace("color=ink,max=562){", "color=ink,max=562){if(bindingLine(s,x,y,24,color,max,true))return;")
        .replace("text(label,x,y-2,24,ink,'center',w-9)",
            "hot(x-w/2,y-24,w,42,label==='H'?'{cards}':'{skill}')")
        .replace("key(311,m,'H');arrow(378,m,1,col,.7)", "if(globalThis.wideKeys?.includes('H')){key(314,m,'H',104);arrow(389,m,1,col,.52)}else{key(311,m,'H');arrow(378,m,1,col,.7)}")
        .replace("key(272,m,'J',68)", "key(272,m,'J',globalThis.wideKeys?.includes('J')?116:68)");
}

function tokenize(s) {
    return s.replace(/\bH\b/g, "{cards}").replace(/\bJ\b/g, "{skill}");
}

async function compile() {
    const html = fs.readFileSync(process.argv[2], "utf8");
    // Drop the simulated world, preserving the transparent corners, ribbon and chapter tabs.
    const start = html.indexOf("a.drawImage(back,");
    const end = html.indexOf("if(!small){", start);
    assert(start > 0 && end > start && html.includes("root.reader={ready,"));
    const source = (html.slice(0, start) + html.slice(end))
        .replace("root.reader={ready,", "root.reader={ready, get regions(){return links.slice()},");
    const browser = await chromium.launch({ executablePath:process.env.CHROME_BIN, args:["--disable-gpu"] });
    try {
        const page = await browser.newPage({ viewport:{width:1650,height:1080} });
        await page.route("**/*", route => route.abort());
        await page.setContent(adaptReader(source));
        await page.evaluate(() => document.getElementById("rn-reader").reader.ready);
        // Only the last-page note needs the two characters missing from the demo font.
        await page.evaluate(async ({more, icon, font}) => {
            globalThis.more = more;
            const face = new FontFace("RenPixel", "url("+font+")", {unicodeRange:"U+8BA1,U+7A3F"});
            document.fonts.add(await face.load());
            const image = new Image();
            image.src = icon;
            await image.decode();
            globalThis.mimiBook = image;
        }, {
            more,
            icon:"data:image/png;base64," + fs.readFileSync(path.join(assets, "textures/item/mimi_design.png"), "base64"),
            font:"data:font/ttf;base64," + fs.readFileSync(path.join(assets, "mimi/reader.ttf"), "base64")
        });
        const pages = [];
        fs.mkdirSync(art, {recursive:true});
        async function capture(index, wideKeys = "") {
            const spread = await page.evaluate(({index, wideKeys}) => {
                globalThis.wideKeys = wideKeys;
                const root = document.getElementById("rn-reader"), r = root.reader;
                function show() {
                    r.go(index === 12 ? 0 : index*2);
                    if (index === 12) r.showMenu();
                }
                show();
                if (r.info.small) throw Error("Desktop layout required");
                const png = root.querySelector("canvas").toDataURL().split(",")[1];
                const text = index === 12 ? [r.topics.slice(0,6),r.topics.slice(6)] :
                    r.pages.slice(index*2,index*2+2);
                const links = r.regions.map(({x,y,w,h,title,fn}) => {
                    // The inline reader stores regions relative to the top-left of the paper.
                    const rect = [x+100,y+58,w,h].map(Math.round);
                    if (!fn) return {rect,label:title};
                    show();
                    fn();
                    return {rect,label:title,to:r.info.toc ? 12 :
                        title === "返回阅读" ? -1 : r.info.cur};
                });
                return {png,links,text:text.map(parts => parts.flat().join("\n"))};
            }, {index, wideKeys});
            for (const link of spread.links) link.label = tokenize(link.label);
            const bytes = Buffer.from(spread.png,"base64");
            assert.equal(bytes.readUInt32BE(16),3120);
            assert.equal(bytes.readUInt32BE(20),2040);
            for (const {rect:[x,y,w,h],to} of spread.links) {
                assert(x>=0 && y>=0 && x+w<=1560 && y+h<=1020 && w>0 && h>0);
                assert(to===undefined || (Number.isInteger(to) && to>=-1 && to<=12));
            }
            return {bytes, links:spread.links, text:spread.text};
        }
        function save(bytes, half, name) {
            execFileSync("magick",["png:-","-crop","1560x2040+"+(1560*half)+"+0","+repage",
                "-filter","Box","-resize","50%","-strip","PNG32:"+path.join(art,name)],{input:bytes});
            return "astral_dice:textures/gui/ren/"+name;
        }
        for (let i = 0; i <= 12; i++) {
            const spread = await capture(i);
            if (i === 11) spread.text[1] += "\n" + more.join("\n");
            if(i===12) for(let n=0;n<12;n++) assert(spread.links.some(link=>link.to===n));
            const variants = new Map();
            for (let half = 0; half < 2; half++) {
                const stem = "page_" + String(2*i+half+1).padStart(2,"0");
                const image = save(spread.bytes, half, stem+".png");
                const labels = spread.links.filter(l=>Math.floor(l.rect[0]/780) === half).map(l=>l.label);
                const wide = {};
                for (const [mode, keys] of [["cards","H"], ["skill","J"], ["both","HJ"]]) {
                    if (keys.includes("H") && !labels.includes("{cards}")) continue;
                    if (keys.includes("J") && !labels.includes("{skill}")) continue;
                    if (!variants.has(keys)) variants.set(keys, await capture(i, keys));
                    const variant = variants.get(keys);
                    wide[mode] = save(variant.bytes, half, stem+"_"+mode+".png");
                    assert.equal(variant.links.length, spread.links.length);
                    spread.links.forEach((link, n) => {
                        const alt = variant.links[n];
                        assert.equal(alt.label, link.label);
                        assert.equal(alt.to, link.to);
                        if ((keys.includes("H") && link.label === "{cards}") ||
                            (keys.includes("J") && link.label === "{skill}")) {
                            link.wide_rect ??= alt.rect;
                            assert.deepEqual(alt.rect, link.wide_rect);
                        } else assert.deepEqual(alt.rect, link.rect);
                    });
                }
                pages.push({type:"patchouli:image", images:[image], border:false, ren_text:tokenize(spread.text[half]),
                    ...(!half && {ren_links:spread.links}), ...(Object.keys(wide).length && {ren_wide:wide})});
            }
        }
        const slots = pages.flatMap(p => p.ren_links || []).filter(l => /^\{(cards|skill)\}$/.test(l.label));
        assert.equal(slots.filter(l => l.label === "{cards}").length, 4);
        assert.equal(slots.filter(l => l.label === "{skill}").length, 6);
        assert(pages[17].ren_text.includes("练怪力乱神的主被动"));
        assert(pages[23].ren_text.endsWith(more[1]));
        assert.deepEqual(pages[22].ren_links.filter(l => l.label === "{mimi_design}").map(l => l.rect),
            [[843, 759, 72, 72]]);
        const sample = pages[18].ren_links.map(l => l.label);
        for (const label of ["{locked_chip}", "{locked_chip_icon}"]) {
            assert.equal(sample.filter(s => s === label).length, 1);
        }
        write("categories/start",{name:"astral_dice.guide.name",description:"astral_dice.guide.landing",icon:"astral_dice:dice"});
        write("entries/rules",{name:"astral_dice.guide.name",category:"astral_dice:start",icon:"astral_dice:dice",pages});
        console.log(pages.length,"pages,",pages.flatMap(p=>p.ren_links||[]).length,"regions");
    } finally {
        await browser.close();
    }
}
compile().catch(error=>{console.error(error);process.exitCode=1});
