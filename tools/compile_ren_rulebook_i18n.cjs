// Compile localized versions (zh_tw, en_us, ja_jp) of Ren's Rulebook into Patchouli image pages.
// NODE_PATH must include playwright-core (or playwright), and CHROME_BIN must point to Chrome.
// Usage: node tools/compile_ren_rulebook_i18n.cjs <offline_html> <locale>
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

const [htmlPath, locale] = process.argv.slice(2);
if (!htmlPath || !["zh_tw", "en_us", "ja_jp"].includes(locale)) {
    throw Error("Usage: node tools/compile_ren_rulebook_i18n.cjs <offline_html> <zh_tw|en_us|ja_jp>");
}

const repo = path.resolve(__dirname, "..");
const assets = path.join(repo, "common/src/main/resources/assets/astral_dice");
const data = JSON.parse(fs.readFileSync(path.join(repo, `docs/i18n/manuals/astral_guide/${locale}.json`), "utf8"));
const book = path.join(assets, `patchouli_books/astral_guide/${locale}`);
const art = path.join(assets, `textures/gui/ren/${locale}`);
const fontFile = path.join(assets, `mimi/reader_${locale}.ttf`);
assert(fs.existsSync(fontFile), `Missing subset font: ${fontFile}`);
assert.equal(data.pages.length, 24);
assert.equal(data.topics.length, 12);
assert.equal(data.chapters.length, 4);

function write(name, obj) {
    const file = path.join(book, name + ".json");
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, JSON.stringify(obj, null, 2) + "\n", "utf8");
}

// Per-locale UI string bundle injected into the offline HTML script.
const EXTRA_UI = {
    zh_tw: {
        chapterFmt: ["第一章", "第二章", "第三章", "第四章"],
        tocOtherPage: "另一頁目錄",
        backShort: "返回",
        gotoPageFmt: "前往第 {p} 頁",
        p1Hot: ["骰子", "立牌", "卡牌", "籌碼"],
        you: "你",
        atkDie: "攻擊骰",
        defDie: "防禦骰",
        beforePick: "拾取前",
        afterPick: "拾取後",
        p12: ["直接生效", "選擇目標", "選人再選牌"],
        p14: ["攻擊牌", "防禦牌", "效果牌"],
        confirmBuy: "確認購買",
        p19: ["黏液培養", "四季試驗田", "牧場新生"],
        p23: ["星願鐵砧", "社區終端", "隊伍"],
        labelsExtra: {
            star_coin_wallet_button: "星幣錢包",
            star_coin_button: "取出星幣",
            dice_blessing: "骰神賜福",
            healing: "治癒",
            empty_chip_slot: "籌碼槽",
            empty_dice_slot: "骰子槽",
            empty_stand_slot: "立牌槽",
            gift_from_sky: "天降之物",
            hand_erasure: "手牌抹殺",
            dice: "普通骰子",
        },
        richRegex: "(鼠鼠|米米|[0-9]+(?:[～–][0-9]+)?|骰神賜福|戰鬥牌|效果牌|星幣錢包|商品補貨|主動技能就緒|卡牌欄|飾品欄|謎之快閃記憶體|奇怪的問號|派對社群終端|星願鐵砧|全體事件|確認結題|提交材料|接受委託|研究檔案|重看對話|取出快閃記憶體|Shift|[HJ])",
        richWarm: "鼠鼠|米米|骰神賜福|奇怪",
        p6Colon: false,
        p18Mode: "fw",
        p24Mode: "fw",
    },
    en_us: {
        chapterFmt: ["Ch. 1", "Ch. 2", "Ch. 3", "Ch. 4"],
        tocOtherPage: "Other Index Page",
        backShort: "Back",
        gotoPageFmt: "Go to p. {p}",
        p1Hot: ["Dice", "Signs", "Cards", "Chips"],
        you: "You",
        atkDie: "ATK Die",
        defDie: "DEF Die",
        beforePick: "Before",
        afterPick: "After",
        p12: ["Instant", "Pick Target", "Pick + Card"],
        p14: ["Attack Card", "Defense Card", "Effect Card"],
        confirmBuy: "Buy",
        p19: ["Slime Lab", "4-Season Plot", "Ranch Life"],
        p23: ["Astral Anvil", "Terminal", "Party"],
        labelsExtra: {
            star_coin_wallet_button: "Star Coin Wallet",
            star_coin_button: "Take Star Coin",
            dice_blessing: "Dice Blessing",
            healing: "Healing",
            empty_chip_slot: "Chip Slot",
            empty_dice_slot: "Die Slot",
            empty_stand_slot: "Sign Slot",
            gift_from_sky: "Gift from the Sky",
            hand_erasure: "Hand Erasure",
            dice: "Dice",
        },
        richRegex: "(Mouse|Mimi|[0-9]+(?:[–-][0-9]+)?|Dice Blessing|Battle Cards?|Effect Cards?|Star Coin Wallet|Restock|Active Skill Ready|Card Inventory|Curios|Mystery Flash Drives?|Strange Question Mark|Party Community Terminal|Astral Anvil|Global Events?|Confirm Completion|Submit Materials|Accept Task|Research Archives|Replay Dialogue|Eject Flash Drive|Shift|\\b[HJ]\\b)",
        richWarm: "^(Mouse|Mimi|Dice Blessing|Strange)",
        p6Colon: true,
        p18Mode: "sp2",
        p24Mode: "arrow",
    },
    ja_jp: {
        chapterFmt: ["第1章", "第2章", "第3章", "第4章"],
        tocOtherPage: "もう一方の目次",
        backShort: "戻る",
        gotoPageFmt: "{p} ページへ",
        p1Hot: ["ダイス", "スタンド", "カード", "チップ"],
        you: "あなた",
        atkDie: "攻撃ダイス",
        defDie: "防御ダイス",
        beforePick: "拾う前",
        afterPick: "拾った後",
        p12: ["即時発動", "対象選択", "人→カード"],
        p14: ["攻撃カード", "防御カード", "効果カード"],
        confirmBuy: "購入確定",
        p19: ["スライム培養", "四季の試験畑", "牧場の新生"],
        p23: ["星願の金床", "端末", "パーティ"],
        labelsExtra: {
            star_coin_wallet_button: "スターコイン財布",
            star_coin_button: "コイン取出",
            dice_blessing: "ダイス神の祝福",
            healing: "治癒",
            empty_chip_slot: "チップ枠",
            empty_dice_slot: "ダイス枠",
            empty_stand_slot: "スタンド枠",
            gift_from_sky: "天からの贈り物",
            hand_erasure: "手札抹消",
            dice: "ダイス",
        },
        richRegex: "(ミミ|[0-9]+(?:[～–][0-9]+)?|ダイス神の祝福|戦闘カード|効果カード|スターコイン財布|商品補充|スキル準備完了|カードインベントリ|アクセサリ欄|謎のフラッシュメモリ|不思議なハテナ|パーティコミュニティ端末|星願の金床|全体イベント|完了確定|素材提出|依頼を受諾|研究アーカイブ|会話を見返す|メモリ取出|Shift|[HJ])",
        richWarm: "^(ミミ|ダイス神の祝福|不思議)",
        p6Colon: false,
        p18Mode: "fw",
        p24Mode: "arrow",
    },
};

const cfg = {
    locale,
    title: data.title,
    chapters: data.chapters,
    topics: data.topics,
    ui: data.ui,
    labels: { ...data.labels, ...EXTRA_UI[locale].labelsExtra },
    pages: data.pages.map(p => [p.title, p.body, p.caption]),
    more: [data.ui.more_line1, data.ui.more_line2],
    extra: EXTRA_UI[locale],
};

// Injected helper functions evaluated inside the page.
function bindingLine(value, x, y, size, color, limit, styled) {
    const parts = /^([^HJ]*?)\b([HJ])\b(.*)$/.exec(value);
    if (!parts) return false;
    const [, before, key, after] = parts;
    const wide = globalThis.wideKeys?.includes(key);
    const w = size === 36 ? (wide ? 124 : 44) : (wide ? 108 : 32);
    const h = size === 36 ? 36 : 28;
    c.save();
    c.font = size + 'px RenPixel, "Microsoft YaHei",sans-serif';
    const prefix = c.measureText(before).width;
    const width = prefix + w + c.measureText(after).width;
    c.translate(x, y);
    if (width > limit) c.scale(limit / width, 1);
    const print = (s, at) => styled ? rich(s, at, 0, color) : text(s, at, 0, size, color);
    if (before) print(before, 0);
    edge(prefix, -h / 2, w, h, "#d9a978", 3);
    edge(prefix + 2, 2 - h / 2, w - 4, h - 4, "#ffedc7", 2);
    hot(prefix, -h / 2, w, h, key === "H" ? "{cards}" : "{skill}");
    if (after) print(after, prefix + w);
    c.restore();
    return true;
}

function lockedCaption(x, y) {
    if (!actual) return;
    const icon = links.at(-1);
    if (icon?.title !== labels.medkit_complete_chip) throw Error("Missing locked chip icon: " + icon?.title);
    icon.title = "{locked_chip_icon}";
    hot(x - 72, y - 16, 144, 32, "{locked_chip}");
}

function readingTip() {
    edge(3, 692, 554, 91, "#f7e5cf");
    c.drawImage(globalThis.mimiBook, 12, 701, 72, 72);
    hot(12, 701, 72, 72, "{mimi_design}");
    text(globalThis.more[0], 96, 720, 24, ink, "left", 448);
    text(globalThis.more[1], 96, 753, 24, teal, "left", 448);
}

function drawCheck(cx, cy) {
    c.save();
    c.fillStyle = "#ffffff";
    c.fillRect(cx - 7, cy + 1, 4, 4);
    c.fillRect(cx - 4, cy + 4, 4, 4);
    c.fillRect(cx - 1, cy + 1, 4, 4);
    c.fillRect(cx + 2, cy - 2, 4, 4);
    c.fillRect(cx + 5, cy - 5, 4, 4);
    c.restore();
}

function adaptReader(source) {
    const cfgJson = JSON.stringify(cfg);
    // Replace embedded @font-face woff2 with placeholder so we load reader_<locale>.ttf cleanly.
    let out = source.replace(/@font-face\{font-family:RenPixel;[^}]+\}/, "");
    // Inject localized data right after the parsed JSON line.
    const anchor = "const {pages,topics,chapters,labels,models,vanillaShapes}=";
    const aIdx = out.indexOf(anchor);
    assert(aIdx > 0, "Missing data anchor");
    const lineEnd = out.indexOf("\n", aIdx);
    const dataPatch = `\nconst _I18N=${cfgJson};pages.splice(0,pages.length,..._I18N.pages);topics.splice(0,topics.length,..._I18N.topics);chapters.splice(0,chapters.length,..._I18N.chapters);Object.assign(labels,_I18N.labels);globalThis.I18N=_I18N;`;
    out = out.slice(0, lineEnd) + dataPatch + out.slice(lineEnd);

    // Replace rich() keyword highlighter
    out = out.replace(
        /function rich\(s,x,y,color=ink,max=562\)\{[\s\S]*?\n\}/,
        `function rich(s,x,y,color=ink,max=562){
 if(bindingLine(s,x,y,24,color,max,true))return;
 const re=new RegExp(globalThis.I18N.extra.richRegex,'g');
 const warm=new RegExp(globalThis.I18N.extra.richWarm);
 const chunks=s.split(re);
 c.font='24px RenPixel, "Microsoft YaHei",sans-serif';
 const full=c.measureText(s).width;c.save();c.translate(x,y);if(full>max)c.scale(max/full,1);
 let off=0;chunks.forEach((a,i)=>{let col=color;if(i%2)col=/^[0-9]|^Shift|^[HJ]$/.test(a)?'#a83a12':warm.test(a)?rose:teal;
 text(a,off,0,24,col);off+=c.measureText(a).width});c.restore();
}`
    );

    // Replace hardcoded labels in loadVanillaModels()
    out = out.replace(
        /Object\.assign\(labels,\{star_coin_wallet_button:[^}]+\}\)/,
        "Object.assign(labels,globalThis.I18N.extra.labelsExtra)"
    );

    // Replace hardcoded recipe names
    out = out.replace("const [items,out,label]=recipes[p]", "const [items,out]=recipes[p],label=labels[out]");

    // Replace picture() hardcoded labels and scale down Star Anvil icon on page 23 to 75px (matching 6f9ffcc5c)
    out = out
        .replace("text('队伍',389,m-44,24,teal);icon('star_coin_wallet_button',350,m+36,48);text('星币钱包',389,m+36,24,gold);",
                 "text(labels.team,389,m-44,24,teal,'left',168);icon('star_coin_wallet_button',350,m+36,48);text(labels.star_coin_wallet_button,389,m+36,24,gold,'left',168);")
        .replace("text('你',96,m+67,24,col,'center');text('僵尸',460,m+67,24,'#536439','center');",
                 "text(globalThis.I18N.extra.you,74,m+67,24,col,'center',92);text(labels.hostile,478,m+67,24,'#536439','center',128);")
        .replace("icon('dice_blessing',218,m+68,38);text('骰神赐福',252,m+68,24,teal);",
                 "icon('dice_blessing',186,m+68,36);text(labels.dice_blessing,214,m+68,24,teal,'left',178);")
        .replace("[125,'攻击骰','sword',4],[436,'防御骰','hostile',2]",
                 "[125,globalThis.I18N.extra.atkDie,'sword',4],[436,globalThis.I18N.extra.defDie,'hostile',2]")
        .replace("text(n==='0'?'拾取前':'拾取后',x,m+59,24,ink,'center')",
                 "text(n==='0'?globalThis.I18N.extra.beforePick:globalThis.I18N.extra.afterPick,x,m+59,24,ink,'center',190)")
        .replace("[['mimi_sign','直接生效'],['ren_sign','选择目标'],['al_sign','选人再选牌']]",
                 "[['mimi_sign',globalThis.I18N.extra.p12[0]],['ren_sign',globalThis.I18N.extra.p12[1]],['al_sign',globalThis.I18N.extra.p12[2]]]")
        .replace("[['attack_card_medium','攻击牌'],['defense_card_medium','防御牌'],['effect_card_donut','效果牌']]",
                 "[['attack_card_medium',globalThis.I18N.extra.p14[0]],['defense_card_medium',globalThis.I18N.extra.p14[1]],['effect_card_donut',globalThis.I18N.extra.p14[2]]]")
        .replace("text('大背包',81,m+51,24,col,'center');",
                 "text(labels.big_backpack_chip,81,m+51,24,col,'center',156);")
        .replace("text('筹码槽',492,m+51,24,teal,'center');text('确认购买',282,m+51,24,teal,'center');",
                 "text(labels.empty_chip_slot,492,m+51,24,teal,'center',148);text(globalThis.I18N.extra.confirmBuy,282,m+51,24,teal,'center',180);")
        .replace("['黏液培养','四季试验田','牧场新生']",
                 "globalThis.I18N.extra.p19")
        .replace("text('✓',x+53,m1-6,24,'#ffffff','center',24)",
                 "drawCheck(x+53,m1-7)")
        .replace("text('医疗箱-完备治疗',424,m+49,24,teal,'center');",
                 "text(labels.medkit_complete_chip,424,m+49,24,teal,'center',250);")
        .replace("text('天降之物',120,m+61,24,teal,'center');text('手牌抹杀',440,m+61,24,rose,'center');",
                 "text(labels.gift_from_sky,120,m+61,24,teal,'center',215);text(labels.hand_erasure,440,m+61,24,rose,'center',215);")
        .replace("i===0?108:75", "75")
        .replace("['星愿铁砧','社区终端','队伍'][i],x,m+63,24,col,'center'",
                 "globalThis.I18N.extra.p23[i],x,m+63,24,col,'center',170")
        .replace("'前往第 17 页'", "globalThis.I18N.extra.gotoPageFmt.replace('{p}',17)")
        .replace("'前往第 '+(tar+1)+' 页'", "globalThis.I18N.extra.gotoPageFmt.replace('{p}',tar+1)")
        .replace("['骰子','立牌','卡牌','筹码'][j]", "globalThis.I18N.extra.p1Hot[j]")
        // running headers & chapter prefix
        .replace("right?'第'+'一二三四'[i]+'章　'+chapters[i]:'恋的规则书'",
                 "right?(globalThis.I18N.extra.chapterFmt[i]+(globalThis.I18N.locale==='en_us'?' · ':'　')+chapters[i]):globalThis.I18N.title")
        // Ensure left running line starts AFTER actual title width so long EN/JA titles don't collide
        .replace("line(204,70,slim?288:325,'#ddbc95')",
                 "line(Math.min(510,72+c.measureText(title).width),70,Math.max(0,(slim?492:529)-Math.min(510,72+c.measureText(title).width)),'#ddbc95')")
        // p18 split & layout with max widths
        .replace(
            `const [drive,theme,name,hint]=s.split('　'),yy=457+j*70;
    crop('faces',352+32*j,272,32,32,1,yy-27,55,55);
    icon(drives[j],93,yy,43);
    text(drive,128,yy,24,ink);text(theme,196,yy,24,['#966014','#216952','#a83055','#295ca3','#864184'][j]);
    text(name,263,yy,24,ink);text(hint,350,yy,24,note,'left',211);`,
            `const parts=globalThis.I18N.extra.p18Mode==='sp2'?s.trim().split(/\\s{2,}/):s.split(/\\u3000+/);
    const [drive,theme,name,hint]=parts,yy=457+j*70;
    crop('faces',352+32*j,272,32,32,1,yy-27,55,55);
    icon(drives[j],93,yy,43);
    if(globalThis.I18N.locale==='en_us'){
      text(drive,122,yy-13,20,ink,'left',108);text(theme,122,yy+13,20,['#966014','#216952','#a83055','#295ca3','#864184'][j],'left',108);
      text(name,240,yy,20,ink,'left',95);text(hint,344,yy,20,note,'left',212);
    }else if(globalThis.I18N.locale==='ja_jp'){
      text(drive,122,yy-13,20,ink,'left',108);text(theme,122,yy+13,20,['#966014','#216952','#a83055','#295ca3','#864184'][j],'left',108);
      text(name,240,yy,20,ink,'left',98);text(hint,346,yy,20,note,'left',210);
    }else{
      text(drive,128,yy,24,ink,'left',64);text(theme,196,yy,24,['#966014','#216952','#a83055','#295ca3','#864184'][j],'left',64);
      text(name,263,yy,24,ink,'left',82);text(hint,344,yy,24,note,'left',214);
    }`
        )
        // p24 FAQ split & reading tip
        .replace("ruled(398);", "ruled(382);readingTip();")
        .replace("const [q,r]=s.split('　'),k=[6,9,13,15,18,20][j],yy=444+j*59;",
                 "const [q,r]=globalThis.I18N.extra.p24Mode==='arrow'?s.split(/[\\s\\u3000]*→[\\s\\u3000]*/):s.split(/\\u3000+/),k=[6,9,13,15,18,20][j],yy=412+j*50;")
        .replace("edge(3,yy-25,554,49,", "edge(3,yy-23,554,45,")
        .replace("hot(1,yy-28,556,56,", "hot(1,yy-24,556,48,")
        .replace("text(q,74,yy,24,ink);text(r,488,yy,24,col,'right');",
                 "text(q,74,yy,24,ink,'left',280);text(r,496,yy,24,col,'right',136);")
        // p6 caption split
        .replace("let [l,r]=s.split('　');text(l,69,yy,24,j===3?rose:teal);text(r,212,yy,24,ink)",
                 "if(globalThis.I18N.extra.p6Colon){let ci=s.indexOf(':');let l=ci>=0?s.slice(0,ci+1):s,r=ci>=0?s.slice(ci+1).trim():'';text(l,46,yy,24,j===3?rose:teal,'left',220);text(r,276,yy,24,ink,'left',270)}else{let [l,r]=s.split(/\\u3000+/);text(l,44,yy,24,j===3?rose:teal,'left',190);text(r||'',242,yy,24,ink,'left',306)}")
        // Keep body/cap lines fitting cleanly inside page column (and clear of p2 jump arrows)
        .replace("}else rich(s,4,yy);", "}else rich(s,4,yy,ink,(p===2&&j>=2)?512:552);")
        .replace("else rich(s,4,yy,note);", "else rich(s,4,yy,note,552);")
        // Directory & navigation chrome
        .replace("running(right?'点击条目翻页':'恋的规则书',rose,right);",
                 "running(right?globalThis.I18N.ui.toc_running_right:globalThis.I18N.title,rose,right);")
        .replace("text(right?'商店、研究与事件':'入门目录',102,141,36,rose);",
                 "text(right?globalThis.I18N.ui.toc_right:globalThis.I18N.ui.toc_left,102,141,36,rose,'left',454);")
        .replace("text('返回阅读',280,809,24,rose,'center');hot(172,771,216,78,'返回阅读',showMenu);",
                 "text(globalThis.I18N.ui.return_reading,280,809,24,rose,'center',230);hot(172,771,216,78,globalThis.I18N.ui.return_reading,showMenu);")
        .replace("'另一页目录'", "globalThis.I18N.extra.tocOtherPage")
        .replace("text(m?'返回':'目录',680,46,24,'#fff4d5','center');",
                 "text(m?globalThis.I18N.extra.backShort:globalThis.I18N.ui.directory,680,46,24,'#fff4d5','center',64);")
        .replace("m?'返回阅读':'目录'", "m?globalThis.I18N.ui.return_reading:globalThis.I18N.ui.directory")
        .replace("d===1?'下一页':'上一页'", "d===1?globalThis.I18N.ui.next_page:globalThis.I18N.ui.prev_page")
        .replace("text(toc?'返回':'目录',mapX,by+47,24,'#fff4d5','center');",
                 "text(toc?globalThis.I18N.extra.backShort:globalThis.I18N.ui.directory,mapX,by+47,24,'#fff4d5','center',74);")
        .replace("title:toc?'返回阅读':'目录'", "title:toc?globalThis.I18N.ui.return_reading:globalThis.I18N.ui.directory")
        // Binding line / wide keycaps / locked caption
        .replace("function text(s,", readingTip.toString() + "\n" + bindingLine.toString() + "\n" + lockedCaption.toString() + "\n" + drawCheck.toString() + "\nfunction text(s,")
        .replace("text('░▒▓░▒',118,m+49,24,'#845660','center')", "lockedCaption(118,m+49)")
        .replace("lim=1000){", "lim=1000){if(bindingLine(s,x,y,sz,color,lim,false))return;")
        .replace("text(label,x,y-2,24,ink,'center',w-9)", "hot(x-w/2,y-24,w,42,label==='H'?'{cards}':'{skill}')")
        .replace("key(311,m,'H');arrow(378,m,1,col,.7)",
                 "if(globalThis.wideKeys?.includes('H')){key(314,m,'H',104);arrow(389,m,1,col,.52)}else{key(311,m,'H');arrow(378,m,1,col,.7)}")
        .replace("key(272,m,'J',68)", "key(272,m,'J',globalThis.wideKeys?.includes('J')?116:68)")
        // Update p18 width assertion isn't needed; also prevent long caption text overflow
        .replace("text(s,102,yy,note,438)", "text(s,102,yy,note,438)")
        // Keep font loader waiting for our injected FontFace
        .replace("document.fonts.load('24px RenPixel')", "globalThis._renFontReady");

    return out;
}

function tokenize(s) {
    return s.replace(/\bH\b/g, "{cards}").replace(/\bJ\b/g, "{skill}");
}

async function compile() {
    const html = fs.readFileSync(htmlPath, "utf8");
    const start = html.indexOf("a.drawImage(back,");
    const end = html.indexOf("if(!small){", start);
    assert(start > 0 && end > start && html.includes("root.reader={ready,"));
    const fontB64 = fs.readFileSync(fontFile, "base64");
    const fontBoot = `<script>globalThis._renFontReady=(async()=>{const f=new FontFace("RenPixel","url(data:font/ttf;base64,${fontB64})");document.fonts.add(await f.load());await document.fonts.load("24px RenPixel");})();</script>`;
    let source = adaptReader((html.slice(0, start) + html.slice(end))
        .replace("root.reader={ready,", "root.reader={ready, get regions(){return links.slice()},"));
    source = source.replace("<script>\n(()=>{", fontBoot + "<script>\n(()=>{");
    if (!source.includes("globalThis._renFontReady=(")) {
        source = source.replace(/<script>\s*\(\(\)=>/, fontBoot + "<script>(()=>");
    }
    assert(source.includes("globalThis._renFontReady=("), "Failed to inject font bootstrap");

    const launchOpts = { args: ["--disable-gpu"] };
    if (process.env.CHROME_BIN) launchOpts.executablePath = process.env.CHROME_BIN;
    const browser = await chromium.launch(launchOpts);
    try {
        const page = await browser.newPage({ viewport: { width: 1650, height: 1080 } });
        await page.route("**/*", route => route.abort());
        await page.setContent(source);
        await page.evaluate(() => document.getElementById("rn-reader").reader.ready);
        await page.evaluate(async ({ more, icon }) => {
            globalThis.more = more;
            const image = new Image();
            image.src = icon;
            await image.decode();
            globalThis.mimiBook = image;
        }, {
            more: cfg.more,
            icon: "data:image/png;base64," + fs.readFileSync(path.join(assets, "textures/item/mimi_design.png"), "base64"),
        });

        const pages = [];
        fs.mkdirSync(art, { recursive: true });
        async function capture(index, wideKeys = "") {
            const spread = await page.evaluate(({ index, wideKeys, returnLabel }) => {
                globalThis.wideKeys = wideKeys;
                const root = document.getElementById("rn-reader"), r = root.reader;
                function show() {
                    r.go(index === 12 ? 0 : index * 2);
                    if (index === 12) r.showMenu();
                }
                show();
                if (r.info.small) throw Error("Desktop layout required");
                const png = root.querySelector("canvas").toDataURL().split(",")[1];
                const text = index === 12 ? [r.topics.slice(0, 6), r.topics.slice(6)] :
                    r.pages.slice(index * 2, index * 2 + 2);
                const links = r.regions.map(({ x, y, w, h, title, fn }) => {
                    const rect = [x + 100, y + 58, w, h].map(Math.round);
                    if (!fn) return { rect, label: title };
                    show();
                    fn();
                    return {
                        rect, label: title,
                        to: r.info.toc ? 12 : title === returnLabel ? -1 : r.info.cur
                    };
                });
                return { png, links, text: text.map(parts => parts.flat().join("\n")) };
            }, { index, wideKeys, returnLabel: cfg.ui.return_reading });
            for (const link of spread.links) link.label = tokenize(link.label);
            const bytes = Buffer.from(spread.png, "base64");
            assert.equal(bytes.readUInt32BE(16), 3120);
            assert.equal(bytes.readUInt32BE(20), 2040);
            for (const { rect: [x, y, w, h], to } of spread.links) {
                assert(x >= 0 && y >= 0 && x + w <= 1560 && y + h <= 1020 && w > 0 && h > 0, `Bad rect ${x},${y},${w},${h}`);
                assert(to === undefined || (Number.isInteger(to) && to >= -1 && to <= 12));
            }
            return { bytes, links: spread.links, text: spread.text };
        }
        function save(bytes, half, name) {
            execFileSync("magick", ["png:-", "-crop", "1560x2040+" + (1560 * half) + "+0", "+repage",
                "-filter", "Box", "-resize", "50%", "-strip", "PNG32:" + path.join(art, name)], { input: bytes });
            return `astral_dice:textures/gui/ren/${locale}/${name}`;
        }
        for (let i = 0; i <= 12; i++) {
            const spread = await capture(i);
            if (i === 11) spread.text[1] += "\n" + cfg.more.join("\n");
            if (i === 12) for (let n = 0; n < 12; n++) assert(spread.links.some(link => link.to === n), `Missing TOC link to ${n}`);
            const variants = new Map();
            for (let half = 0; half < 2; half++) {
                const stem = "page_" + String(2 * i + half + 1).padStart(2, "0");
                const image = save(spread.bytes, half, stem + ".png");
                const labels = spread.links.filter(l => Math.floor(l.rect[0] / 780) === half).map(l => l.label);
                const wide = {};
                for (const [mode, keys] of [["cards", "H"], ["skill", "J"], ["both", "HJ"]]) {
                    if (keys.includes("H") && !labels.includes("{cards}")) continue;
                    if (keys.includes("J") && !labels.includes("{skill}")) continue;
                    if (!variants.has(keys)) variants.set(keys, await capture(i, keys));
                    const variant = variants.get(keys);
                    wide[mode] = save(variant.bytes, half, stem + "_" + mode + ".png");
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
                pages.push({
                    type: "patchouli:image", images: [image], border: false, ren_text: tokenize(spread.text[half]),
                    ...(!half && { ren_links: spread.links }), ...(Object.keys(wide).length && { ren_wide: wide })
                });
            }
        }
        const slots = pages.flatMap(p => p.ren_links || []).filter(l => /^\{(cards|skill)\}$/.test(l.label));
        assert.equal(slots.filter(l => l.label === "{cards}").length, 4, `Expected 4 {cards} slots, got ${slots.filter(l => l.label === "{cards}").length}`);
        assert.equal(slots.filter(l => l.label === "{skill}").length, 6, `Expected 6 {skill} slots, got ${slots.filter(l => l.label === "{skill}").length}`);
        assert(pages[23].ren_text.endsWith(cfg.more[1]));
        assert.deepEqual(pages[22].ren_links.filter(l => l.label === "{mimi_design}").map(l => l.rect), [[843, 759, 72, 72]]);
        assert.deepEqual(pages[22].ren_links.filter(l => l.label === cfg.ui.goto_p17 || l.to === 16).map(l => l.rect), []);
        const sample = pages[18].ren_links.map(l => l.label);
        for (const label of ["{locked_chip}", "{locked_chip_icon}"]) {
            assert.equal(sample.filter(s => s === label).length, 1);
        }
        write("categories/start", { name: "astral_dice.guide.name", description: "astral_dice.guide.landing", icon: "astral_dice:dice" });
        write("entries/rules", { name: "astral_dice.guide.name", category: "astral_dice:start", icon: "astral_dice:dice", pages });
        console.log(locale, ":", pages.length, "pages,", pages.flatMap(p => p.ren_links || []).length, "regions");
    } finally {
        await browser.close();
    }
}
compile().catch(error => { console.error(error); process.exitCode = 1; });
