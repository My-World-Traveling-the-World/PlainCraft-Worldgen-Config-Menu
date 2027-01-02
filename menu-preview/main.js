const themes = {
  home:['云游四海','compass','',5,'#f1cf89'],
  worlds:['选择世界','globe-hemisphere-east','',1,'#f1cf89'],
  create:['创建新的世界','plus-square','',4,'#f1cf89'],
  optionsHub:['游戏选项','gear-six','',1,'#f1cf89'],
  options:['游戏选项','sliders-horizontal','预览中调整的选项仅在当前标签页内生效。',1,'#f1cf89'],
  video:['视频设置','monitor',escapeText(videoSummary()),2,'#a7ddd4'],
  resourcePacks:['资源包','package','',1,'#f1cf89'],
  rules:['游戏规则','scroll','为这个世界设定玩家、生物和环境规则。',4,'#efd496'],
}
for (const [key, theme] of Object.entries(modThemes)) themes[key] = theme.heading
// 这三个入口沿用工作区已有的配置预览。
const existing = {
  road:['道路配置','path','#ffc282'],
  wall:['长城配置','castle-turret','#efab88'],
  river:['河流配置','waves','#82dded']
}
const menuArt={
  road:'../roadweaver-next/fabric/src/main/resources/assets/roadweaver/textures/gui/config_banner.png',
  wall:'../plaincraft-great-wall/src/client/resources/assets/plaincraft_great_wall/textures/gui/config_banner.png',
  river:'../streams-reflowing-src/src/main/resources/assets/streamsreflowing/textures/gui/config_banner.png',
  tree:'menu-preview/art/scene-7.webp',
  auto:'../plaincraft-autotune/menu-preview/processor.webp',
  terrain:'menu-preview/art/terrain.webp',
  chunk:'../plaincraft-chunky-autogen/src/main/resources/assets/plaincraft-chunky-autogen/textures/gui/chunky/nearby_scene.png'
}
const modules=['tree','auto','terrain','chunk']
const authors=['AC6','CAIMEO','烧烧狐狸','白','水墨春雨天']
const singleMenuUrl=key=>`../云游四海-三模组配置预览.html?only=${key}#${key}`
const previewOrder=['home','optionsHub','resourcePacks','video','worlds','create',...Object.keys(existing),...modules]
const optionGroups=[...new Set(menus.options.map(r=>r.group))]
const optionIcons=['speaker-high','keyboard','t-shirt','chat-circle-dots','translate','person-arms-spread','globe','chart-bar','speedometer','chart-bar']
const videoIcons=['monitor','image','speedometer','sliders-horizontal','mountains','sun','cpu','leaf','cube-transparent','play','sparkle','tree','cube','gear-six','cloud']
const decor='<span class="ornament" aria-hidden="true"><b></b></span>'
const scenes=[1,2,3,4,5,6,7]
for (let i=scenes.length-1;i>0;i--) {
  const j=Math.floor(Math.random()*(i+1))
  ;[scenes[i],scenes[j]]=[scenes[j],scenes[i]]
}
let autoplay=!matchMedia('(prefers-reduced-motion: reduce)').matches
let scene=0, timer, page, nextCategory
let tab=0,worldIndex=0,worldQuery='',fov=70
const saves=[
  {name:'海上长城',mode:'创造',date:'12 月 31 日  08:54',image:4,cheat:true},
  {name:'雪落群峰',mode:'生存',date:'12 月 30 日  22:50',image:2,cheat:false},
  {name:'林海寻踪',mode:'创造',date:'12 月 28 日  10:54',image:7,cheat:true}
]
const world={name:'新的世界',mode:'生存',difficulty:'普通',cheat:false,seed:'',type:'默认',structures:true,chest:false}
const art = n => `url('${new URL(`menu-preview/art/scene-${n}.webp`, document.baseURI).href}')`

function picture(key) {
  return menuArt[key]?`url('${new URL(menuArt[key],document.baseURI).href}')`:art(themes[key][3])
}
const tabNames=['游戏','世界','更多','下载']
function parentPage() {
  if (['options','resourcePacks','video'].includes(page)) return 'optionsHub'
  if (menus[page]) return 'create'
  if (page==='create') return 'worlds'
  return 'home'
}
function go(to,group) {
  if (packPreview.dirty()) {
    ask('放弃资源包调整？','将恢复上次确认的启用列表和优先级。','放弃修改',()=>{packPreview.discard();go(to,group)})
    return
  }
  if (draft && (draft.some((v,i)=>saved[page][i]!==v) || $('#rows input:invalid'))) {
    ask('放弃本页修改？','返回后将恢复到上次保存的预览设置。','放弃修改',()=>{draft=null;go(to,group)})
    return
  }
  if (modal.open) modal.close()
  nextCategory=group
  if (location.hash==='#'+to) render()
  else location.hash=to
}
function render() {
  clearInterval(timer);timer=undefined;draft=null
  if (modal.open) modal.close()
  page=Object.hasOwn(themes,location.hash.slice(1))?location.hash.slice(1):'home'
  document.body.dataset.page=page
  const [label,,,image,color]=themes[page]
  document.title=label+' · 云游四海菜单预览'
  document.body.style.setProperty('--accent',color)
  document.body.style.setProperty('--hero',picture(page))
  document.body.style.setProperty('--art',art(page==='home'?scenes[scene]:image))
  $('#bar').innerHTML=`${page==='home'?`<span class="signature">${icon('compass')} 云游四海</span>`:action('back',themes[parentPage()][0], 'arrow-left','breadcrumb')}
    <div class="grow"></div>${['optionsHub','create'].includes(page)?'':'<div id="extension-slot" hidden></div>'}${page==='home'?'':tool('home','主菜单','house')}${action('overview','菜单总览','squares-four','overview')}`
  if (page==='home') home()
  else if (page==='worlds') worlds()
  else if (page==='create') create()
  else if (page==='optionsHub') options()
  else if (page==='resourcePacks') packPreview.render()
  else if (menus[page]) openSettings(nextCategory)
  else screenRoot.innerHTML='<div class="frame empty">未找到模组预览文件，请在源码工作区内打开。</div>'
  nextCategory=undefined
  if (!['optionsHub','create'].includes(page)) layoutExtensionButtons()
}
function home() {
  addSupportEntry()
  screenRoot.innerHTML=`<section class="home">
    <div class="home-menu">
      <img class="logo" src="menu-preview/art/wayfaring.webp" alt="云游四海">
      <div class="wordmark">${decor}<span>WAYFARING</span>${decor}</div>
      <nav class="actions" aria-label="游戏主菜单">
        ${action('worlds','单人游戏','user','start')}
        ${action('multi','多人游戏','users-three')}
        ${action('realms','Minecraft Realms','crown-simple')}
        <div class="two">${action('optionsHub','选项','gear-six')}${action('quit','退出游戏','sign-out')}</div>
      </nav>
      <div class="shortcuts">${tool('language','语言','translate')}${action('mods','模组菜单','package','mod-entry')}${tool('assist','辅助功能','person-arms-spread')}${tool('create','快速创建世界','plus-square')}</div>
    </div>
    <div class="scene-controls">${tool('prev','上一张背景','caret-left')}<div class="dots"></div>${tool('next','下一张背景','caret-right')}${tool('slideshow','自动切换背景','play')}</div>
  </section>
  <div class="credits"><span>Minecraft 1.21.1　/　Fabric</span><span class="byline">共同作者　${authors.join(' · ')}</span><button data-do="credits">鸣谢与著作权说明 ${icon('arrow-up-right')}</button></div>`
  showScene(scene)
  syncSlideshow()
}
function syncSlideshow() {
  clearInterval(timer)
  if (page!=='home') return
  const button=$('[data-do="slideshow"]')
  button.innerHTML=icon(autoplay?'pause':'play')
  button.title=autoplay?'暂停轮播':'开始轮播'
  button.setAttribute('aria-label',button.title)
  if (autoplay&&!document.hidden) timer=setInterval(()=>{
    if (!modal.open && !tea.open) showScene(scene+1)
  },5000)
}
document.addEventListener('visibilitychange',syncSlideshow)
function showScene(n) {
  scene=(n+scenes.length)%scenes.length
  document.body.style.setProperty('--art',art(scenes[scene]))
  $('.dots').innerHTML=scenes.map((_,i)=>`<button aria-label="背景 ${i+1}" data-scene="${i}" class="${i===scene?'active':''}"></button>`).join('')
}
function menuLinks(keys) {
  return keys.map(key=>{
    if (existing[key]) {
      const [name,glyph,color]=existing[key]
      return `<a href="${singleMenuUrl(key)}" target="_blank" rel="noopener" style="--local:${color}">${icon(glyph)}<span>${name}</span>${icon('arrow-up-right')}</a>`
    }
    const [name,glyph,,,color]=themes[key]
    return `<button data-link="${key}" style="--local:${color}" ${page===key?'class="current"':''}>${icon(glyph)}<span>${name}</span>${icon('caret-right')}</button>`
  }).join('')
}
function overview() {
  dialog('菜单总览',`<div class="jump">${menuLinks(previewOrder)}${action('mods','模组菜单','package')}</div><p class="hint">离线交互预览 · 存档为示例，设置只保存在本标签页。</p>`)
}
function options() {
  const tiles=optionGroups.map((g,i)=>[g,i]).filter(([g])=>!['StutterFix','Spark'].includes(g))
  tiles.splice(1,0,['视频设置','video'])
  tiles.splice(6,0,['资源包','resourcePacks'])
  screenRoot.innerHTML=`<section class="frame general"><div class="title"><h1>游戏选项</h1>${decor}</div>
    <div class="scroll"><div class="fov">${icon('eye')}<label for="field">视场</label><input id="field" type="range" min="30" max="110" value="${fov}"><output for="field">${fov===70?'正常':fov+'°'}</output>${tool('fov','恢复正常视场','arrow-counter-clockwise')}</div>
      <div class="options-grid">${tiles.map(([g,key])=>`<button ${themes[key]?`data-do="${key}"`:`data-settings="${key}"`}>${icon(themes[key]?.[1]||optionIcons[key])}<b>${g}</b>${icon('caret-right')}</button>`).join('')}${action('credits','鸣谢与著作权说明','scroll')}<div id="extension-slot"></div></div></div>
    <footer>${action('mods','模组菜单','package','quiet')}<div class="grow"></div>${action('home','完成','check','primary')}</footer></section>`
  layoutExtensionButtons()
  $('#field').oninput=e=>{
    fov=Number(e.target.value);$('output').value=fov===70?'正常':fov+'°'
  }
}
function worlds() {
  screenRoot.innerHTML=`<section class="frame library"><div class="title"><h1>选择世界</h1>${searchBox('搜索世界名称')}</div>
    <div class="library-body"><div id="saves" class="scroll"></div><div id="featured"></div></div>
    <footer>${action('editWorld','编辑','pencil-simple','quiet')}${action('copyWorld','重新创建','copy','quiet')}${action('deleteWorld','删除','trash','quiet danger')}<div class="grow"></div>${action('create','创建新的世界','plus','primary')}</footer></section>`
  $('#query').value=worldQuery
  $('#query').oninput=e=>{worldQuery=e.target.value; showSaves()}
  showSaves()
}
function showSaves() {
  const visible=saves.filter(s=>normal(s.name).includes(normal(worldQuery)))
  if (!visible.includes(saves[worldIndex])) worldIndex=saves.indexOf(visible[0])
  const world=saves[worldIndex]
  $('#saves').innerHTML=visible.length?visible.map(item=>`<button data-world="${saves.indexOf(item)}" class="save ${item===world?'selected':''}"><span style="background-image:${art(item.image)}"></span><div><b>${escapeText(item.name)}</b><small>${item.date}</small></div>${icon('caret-right')}</button>`).join(''):'<div class="empty">没有找到世界</div>'
  for (const id of ['deleteWorld','copyWorld','editWorld']) $(`[data-do="${id}"]`).disabled=!world
  $('#featured').innerHTML=world?`<article style="--cover:${art(world.image)}"><h2>${escapeText(world.name)}</h2><p>${world.mode}模式　${world.cheat?'允许命令　':''}1.21.1</p>${action('enter','进入选中的世界','play','primary')}</article>`:`<div class="empty">${icon('globe-hemisphere-east')}${action('create','创建新的世界','plus')}</div>`
}
function worldButton(key,label,glyph,values) {
  const current=world[key]
  const field=values?selectInput(label,current,Object.fromEntries(values.map(v=>[v,v])),`data-field="${key}"`):toggle(label,current,`data-field="${key}"`)
  return `<div class="world-field">${icon(glyph)}<span>${label}</span>${field}</div>`
}
function gamePanel() {
  return `<div class="basics"><label class="field-label" for="worldName">世界名称</label><input id="worldName" class="field" data-field="name" maxlength="60" value="${escapeText(world.name)}" placeholder="新的世界">
    ${worldButton('mode','游戏模式','sword',['生存','极限','创造'])}
    ${worldButton('difficulty','难度','skull',['和平','简单','普通','困难'])}
    ${worldButton('cheat','允许命令','terminal-window')}
    <small class="world-folder">${icon('folder-open')}<span id="folder"></span></small>
  </div>
  <div class="modules"><h2>世界配置</h2><div class="module-list">${[...Object.keys(existing),...modules].map(key=>{
    if (existing[key]) {
      const [name,glyph,color]=existing[key]
      return `<a data-menu-art="${key}" href="${singleMenuUrl(key)}" rel="noopener" target="_blank" style="--local:${color};--picture:${picture(key)}">${icon(glyph)}<b>${name}</b>${icon('arrow-up-right')}</a>`
    }
    const [label,glyph,,,color]=themes[key]
    return `<button data-menu-art="${key}" data-link="${key}" style="--local:${color};--picture:${picture(key)}">${icon(glyph)}<b>${label}</b>${icon('caret-right')}</button>`
  }).join('')}</div></div>`
}
function createPanel() {
  if (tab===0) return gamePanel()
  if (tab===1) return `<div class="basics wide"><label class="field-label" for="seed">世界生成器的种子</label><div class="seed"><input id="seed" class="field" value="${escapeText(world.seed)}" data-field="seed" placeholder="留空以随机生成">${tool('random','随机种子','dice-five')}</div>
    ${worldButton('type','世界类型','mountains',['默认','超平坦','大型生物群系','放大化','单一生物群系'])}${worldButton('structures','生成结构','castle-turret')}${worldButton('chest','奖励箱','treasure-chest')}
    ${action('terrain','世界生成配置','sliders-horizontal','quiet')}</div>`
  if (tab===2) return `<div class="extra">${action('rules','游戏规则','scroll')}${action('packs','数据包','package')}${action('experiments','实验性内容','flask')}${action('mods','模组设置','squares-four')}</div>`
  return `<div class="extra">${action('templates','世界模板','mountains')}${action('packs','数据包','package')}${action('local','从本地导入','folder-open')}</div>`
}
function syncWorld() {
  if ($('#folder')) $('#folder').textContent='存档文件夹　'+(world.name.trim()||'新的世界').replace(/[\\/:*?"<>|]/g,'_')
  for (const key of ['chest','cheat','difficulty']) {
    const el=$(`[data-field="${key}"]`)
    if (el) el.disabled=world.mode==='极限'
  }
}
function create() {
  screenRoot.innerHTML=`<section class="frame creation"><div class="title"><h1>创建新的世界</h1><div class="tabs">${tabNames.map((s,i)=>`<button class="${tab===i?'active':''}" data-tab="${i}">${s}</button>`).join('')}</div></div>
    <div class="scroll setup setup-${tab}">${createPanel()}<div id="extension-slot"></div></div><footer>${action('worlds','取消')}<div class="grow"></div>${action('launch','创建新的世界','plus','primary')}</footer></section>`
  layoutExtensionButtons()
  const cards=$('.module-list')
  if (cards) {
    const cover=$('.creation .title')
    const showArt=item=>{
      if (item) cover.style.setProperty('--cover',picture(item.dataset.menuArt))
      else cover.style.removeProperty('--cover')
    }
    const selectArt=e=>showArt(e.target.closest('[data-menu-art]'))
    cards.addEventListener('pointerover',selectArt)
    cards.addEventListener('focusin',selectArt)
    cards.addEventListener('pointerleave',()=>showArt(cards.querySelector('[data-menu-art]:focus-visible')))
    cards.addEventListener('focusout',e=>{
      if (!cards.contains(e.relatedTarget)) showArt(cards.querySelector('[data-menu-art]:hover'))
    })
  }
  syncWorld()
}
function showPreview(title,body) {
  dialog(title,`<p>${body}</p>`,action('close','返回','arrow-left','primary'))
}
function manageWorld(id) {
  const item=saves[worldIndex]
  if (id==='editWorld') {
    dialog('编辑世界',`<label class="field-label" for="rename">世界名称</label><input class="field" id="rename" maxlength="60" value="${escapeText(item.name)}">`,action('close','取消')+action('rename','保存','check','primary'))
    $('[data-do="rename"]').onclick=()=>{
      item.name=$('#rename').value.trim()||item.name;modal.close();worldQuery='';worlds()
    }
  } else if (id==='deleteWorld') {
    dialog('你确定要删除这个世界吗？',
      `<p class="delete-warning">“${escapeText(item.name)}”将会永久消失！<strong>（真的很久！）</strong></p>`,
      action('confirmDelete','删除','trash','danger')+action('close','取消','arrow-left','primary'))
    $('[data-do="close"]').focus()
    $('[data-do="confirmDelete"]').onclick=()=>{modal.close();saves.splice(worldIndex,1);if(!saves.includes(saves[worldIndex]))worldIndex=Math.max(0,Math.min(worldIndex,saves.length-1));showSaves()}
  } else if (id==='copyWorld') {
    world.name=item.name+' 的副本';world.mode=item.mode;world.cheat=item.cheat;tab=0;go('create')
  } else if (id==='enter') showPreview('进入世界',`已选中「${escapeText(item.name)}」。这是离线菜单预览。`)
}
function createSave() {
  const name=world.name.trim()||'新的世界'
  saves.unshift({...world,name,image:4,date:'刚刚创建 · 预览'})
  worldIndex=0;worldQuery='';tab=0;go('worlds');notice('示例世界已加入当前列表')
}
function scenario(id) {
  const info={
    credits:['鸣谢与著作权说明',`云游四海 · WAYFARING<br>共同作者<br>${authors.join('　·　')}<br><br>Minecraft © Mojang AB<br>菜单演示图标 · Phosphor Icons`],
    realms:['Minecraft Realms','登录后可在这里查看受邀的 Realms 世界。离线预览已暂停网络连接。'],
    local:['从本地导入','选择世界存档后，可在此处检查版本和模组兼容性。预览使用示例存档。'],
    quit:['退出游戏','当前为独立预览，关闭浏览器标签页即可结束。']
  }
  if (info[id]) showPreview(...info[id])
  if (id==='multi') dialog('多人游戏',`<label class="field-label" for="serverIp">服务器地址</label><input id="serverIp" class="field" placeholder="输入地址预览直连菜单">`,action('close','取消')+action('connect','直接连接','plugs','primary'))
  if (id==='connect') showPreview('多人游戏','离线预览已暂停网络连接。')
  if (id==='templates') dialog('世界模板',`<div class="jump">${['大型生物群系','超平坦','放大化','默认'].map(type=>`<button data-template="${type}">${icon('mountains')}${type}</button>`).join('')}</div>`)
  if (id==='packs' || id==='experiments') {
    const list=id==='packs'?['原版数据包','Fabric 模组数据','整合包数据']:['村民交易平衡','矿车改进']
    dialog(id==='packs'?'数据包':'实验性内容',list.map(name=>`<label class="check"><input type="checkbox" data-extra="${name}" ${(world[name]??(id==='packs'))?'checked':''}>${name}</label>`).join(''),action('close','完成','check','primary'))
  }
}
function handleClick(e) {
  if (e.target===modal) {
    const b=modal.getBoundingClientRect()
    if (e.clientX<b.left || e.clientX>b.right || e.clientY<b.top || e.clientY>b.bottom) modal.close()
    return
  }
  const el=e.target.closest('button')
  if (!el || el.disabled) return
  const data=el.dataset,id=data.do||''
  if (id==='close') {modal.close();return}
  if (id==='overview') {overview();return}
  if (id==='mods') {modMenu();return}
  if (data.link) {modal.close();if (data.link==='create') tab=0;go(data.link);return}
  if (id==='back') {go(parentPage());return}
  if (id && Object.hasOwn(themes,id)) {if(id==='create') tab=0;go(id);return}
  if (menus[page]) {settingAction(el,id);return}
  if (data.scene!==undefined||id==='next'||id==='prev') {
    showScene(data.scene!==undefined?+data.scene:scene+(id==='next'?1:-1))
    syncSlideshow()
  }
  if (id==='slideshow') {autoplay=!autoplay;syncSlideshow()}
  if (id==='language'||id==='assist'||data.settings!==undefined) go('options',id==='language'?'语言':id==='assist'?'辅助功能设置':optionGroups[+data.settings])
  if (id==='fov') {fov=70;options()}
  if (data.world!==undefined) {worldIndex=+data.world;showSaves()}
  if (data.tab!==undefined) {tab=+data.tab;create()}
  if (data.field) {world[data.field]=!world[data.field];el.setAttribute('aria-checked',String(world[data.field]))}
  if (data.template) {world.type=data.template;tab=1;modal.close();create()}
  if (id==='random') {world.seed=String(Math.floor(Math.random()*1e15));$('#seed').value=world.seed}
  if (id==='launch') createSave()
  if (['enter','copyWorld','editWorld','deleteWorld'].includes(id)) manageWorld(id)
  scenario(id)
}
document.addEventListener('click',handleClick)
document.addEventListener('input',e=>{
  const {field,extra}=e.target.dataset
  if (extra) world[extra]=e.target.checked
  if (!field) return
  world[field]=e.target.value
  if (field==='mode') {
    world.cheat=world.mode==='创造'
    world.difficulty=world.mode==='极限'?'困难':'普通'
    if (world.mode==='极限') world.chest=false
    create()
  } else syncWorld()
})
document.addEventListener('keydown',e=>{
  if (modal.open || tea.open || $('#addon-panel:popover-open')) return
  if (e.key==='Escape' && page!=='home') {
    e.preventDefault()
    if ($('#query')?.value) {$('#query').value='';$('#query').dispatchEvent(new Event('input'))}
    else go(parentPage())
  }
  if (e.ctrlKey && e.key==='k') {e.preventDefault();overview()}
})
window.addEventListener('hashchange',render)
registerOptionButtons()
render()
