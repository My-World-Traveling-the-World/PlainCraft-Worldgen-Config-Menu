// 页面状态只保存在当前预览标签页。配置以便于比较的副本进行编辑。
const $ = selector => document.querySelector(selector)
const screenRoot = $('#screen')
const modal = $('#modal')
const escapeText = s => String(s ?? '').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
const icon = key => `<i class="i i-${key}" aria-hidden="true"></i>`
const action = (id, text, glyph, style='') => `<button type="button" data-do="${id}" class="${style}">${glyph ? icon(glyph) : ''}${text}</button>`
const tool = (id, label, glyph, disabled=false) => `<button type="button" data-do="${id}" class="tool" aria-label="${label}" title="${label}" ${disabled?'disabled':''}>${icon(glyph)}</button>`
const selectInput = (title, value, choices, attrs='') => `<span class="select-box"><select aria-label="${escapeText(title)}" ${attrs}>${Object.entries(choices).map(([v,label])=>`<option value="${escapeText(v)}" ${String(value)===v?'selected':''}>${escapeText(label)}</option>`).join('')}</select>${icon('caret-down')}</span>`
const toggle = (name,on,attrs) => `<button type="button" role="switch" class="switch" aria-label="${escapeText(name)}" aria-checked="${on}" ${attrs}><span></span></button>`
const searchBox = (label='搜索设置') => `<label class="search">${icon('magnifying-glass')}<input id="query" aria-label="${label}" type="search" placeholder="${label}" autocomplete="off"></label>`
const saved = {}
const storageKey = 'wayfaring-menu-demo-v1'
let previous = {}
try {previous = JSON.parse(sessionStorage.getItem(storageKey) || '{}')} catch {}
for (const [page,rows] of Object.entries(menus)) {
  saved[page] = rows.map(item => previous?.[page]?.[item.id] ?? item.value)
}
function storeChanges() {
  const changes = {}
  for (const [name,rows] of Object.entries(menus)) {
    changes[name] = Object.fromEntries(rows.flatMap((row,i)=>saved[name][i]===row.value?[]:[[row.id,saved[name][i]]]))
  }
  try {sessionStorage.setItem(storageKey,JSON.stringify(changes))} catch {}
}
let toastTimer
function notice(text) {
  const el = $('#message')
  el.textContent = text
  el.classList.add('visible')
  clearTimeout(toastTimer)
  toastTimer = setTimeout(()=>el.classList.remove('visible'), 2800)
}
function dialog(title, content, footer='') {
  modal.innerHTML = `<header><h2 id="dialog-title">${escapeText(title)}</h2>${tool('close','关闭','x')}</header><div class="dialog-body">${content}</div>${footer ? `<footer>${footer}</footer>` : ''}`
  if (!modal.open) modal.showModal()
}
function ask(title, content, ok, apply) {
  dialog(title,`<p>${escapeText(content)}</p>`,action('close','取消')+action('confirm',ok,'check','primary'))
  $('[data-do="confirm"]').onclick = () => {modal.close(); apply()}
}
function describe(row) {
  const available = row.min != null && row.max != null ? `${row.min} — ${row.max} ${row.unit || ''}` : ''
  dialog(row.name,`<p>${escapeText(row.desc || row.group)}</p>${available ? `<p>范围　${available}</p>` : ''}<p>默认　${escapeText(formatted(row,row.default))}</p><code>${escapeText(row.id)}</code>`)
}
function formatted(row,v) {
  if (row.type==='BOOLEAN') return v?'开启':'关闭'
  return row.choices?.[v] ?? (v === '' ? '空' : v)
}
const normal = s=>String(s).trim().toLowerCase()
let draft, category, search, currentRows, groupNames
const ruleIcons = ['user','paw-print','globe','chat-circle-dots']
function openSettings(selected) {
  currentRows=menus[page]
  groupNames=[...new Set(currentRows.map(row=>row.group))]
  category=groupNames.includes(selected)?selected:groupNames[0]
  draft=saved[page].slice()
  search=''
  const [label,glyph,note]=themes[page]
  const treeArt = page==='tree'?'<img class="tht-logo" src="../tanshugetrees/menu-preview/tht.webp" alt="THT">':''
  const videoActions=page==='video'?`${action('shaders','光影包','sun','quiet')}${tool('sodiumInfo','请我们喝杯咖啡！','coffee')}`:''
  screenRoot.innerHTML=`<section class="frame settings">
    <div class="banner">${treeArt || `<div class="crest">${icon(glyph)}</div>`}<div class="heading"><h1>${label}</h1><p>${note}</p></div>${searchBox(page==='tree'?'搜索参数或树种':'搜索全部选项')}</div>
    <div class="split"><aside id="groups" aria-label="选项分类"></aside><div class="board">
      <div id="subhead"></div><div class="scroll" id="rows"></div>
    </div></div>
    <footer>${videoActions}${action('resetGroup','重置本组','arrow-counter-clockwise','quiet')}<span id="changes" aria-live="polite"></span><div class="grow"></div>${action('back','取消')}${action('save',page==='video'?'完成':'保存并返回','check','primary')}</footer>
  </section>`
  $('#query').oninput=e=>{if (!validInput()) {e.target.value=search;return} search=normal(e.target.value); renderList()}
  renderList()
  $('#groups button.active')?.scrollIntoView({block:'nearest',inline:'nearest'})
}
function getFiltered() {
  return currentRows.map((r,i)=>i).filter(i=>{
    const r=currentRows[i]
    if (search) return normal([r.name,r.group,r.id,r.desc].join(' ')).includes(search)
    return r.group===category
  })
}
function headerText() {
  if (page==='video') return videoProvider(category)?.version || ''
  if (page==='tree' && category==='巨树生成') return '配置下次生成的新区域，已生成的森林会保留。'
  if (page==='auto' && category==='整机调优') return 'Ryzen 7 5700X  ·  RTX 4060  ·  31 GB  ·  上次为均衡档'
  if (page==='wall' && category==='长度与范围') {
    const n=Number(draft[currentRows.findIndex(r=>r.id==='wallLengthBlocks')])
    return n ? `以主轴中点为准，两侧各约 ${(n/2).toLocaleString('zh-CN')} 格` : '无限长城按开局预热长度规划'
  }
  if (page==='chunk' && category==='自动任务') return `半径约 ${Number(draft[currentRows.findIndex(r=>r.id==='radiusChunks')])*16} 格`
  return ''
}
function renderList(keep=false) {
  const panel=$('#rows'), y=keep?panel.scrollTop:0
  const icons = {options:optionIcons,video:videoIcons,rules:ruleIcons}[page] || modThemes[page].icons
  $('#groups').innerHTML=groupNames.map((g,i)=>{
    const amount=currentRows.filter(r=>r.group===g).length
    const provider=page==='video'?videoProvider(g):null
    const version=provider?`<span class="provider-version" title="${escapeText(provider.name)}">${escapeText(provider.version)}</span>`:''
    return `<button data-group="${i}" class="${!search&&g===category?'active':''}">${icon(icons[i])}<span>${g}${version}</span><small>${amount}</small></button>`
  }).join('')
  if (page==='options') $('#groups').insertAdjacentHTML('beforeend',action('video','视频设置','monitor')+action('resourcePacks','资源包','package'))
  const filtered=getFiltered()
  $('#subhead').innerHTML=`<h2>${search?`找到 ${filtered.length} 项`:category}</h2><small id="summary">${search?'':escapeText(headerText())}</small>${search?action('clear','清除搜索','x','quiet'):''}`
  const species=filtered.length && filtered.every(i=>currentRows[i].species)
  panel.classList.toggle('species',!!species)
  panel.innerHTML=filtered.length?filtered.map(i=>{
    const heading=currentRows[i].section
    return (heading&&!search?`<h3 class="row-section">${escapeText(heading)}</h3>`:'')+renderRow(i)
  }).join(''):`<div class="empty">${icon('magnifying-glass')}<span>没有匹配的选项</span>${action('clear','查看全部')}</div>`
  if (page==='tree' && category==='巨树生成' && !search) panel.insertAdjacentHTML('beforeend',forestLinks())
  panel.scrollTop=y
  $('[data-do="resetGroup"]').disabled=!filtered.length
  $('[data-do="resetGroup"]').lastChild.textContent=search?'重置搜索结果':'重置本组'
  refreshState()
}
// Voxy 的细分滑块使用对数刻度，数值框显示实际像素数。
function sliderValue(row,value) {
  if (row.scale!=='voxySubdivision') return value
  return Math.floor(100*Math.log(value/28)/Math.log(256/28))
}
function renderRow(i) {
  const row=currentRows[i],v=draft[i]
  const name=escapeText(row.name)
  const info=escapeText(search?row.group:row.desc)
  const art=row.species?treeIcon(row):''
  const hint=row.desc || row.id
  let widget
  switch(row.type) {
    case 'BOOLEAN':widget=toggle(name,v,`data-switch="${i}"`);break
    case 'ENUM':widget=selectInput(row.name,v,row.choices,`data-index="${i}"`);break
    case 'LIST':case 'TEXT':
      widget=`<button class="edit-value" data-edit="${i}"><span>${escapeText(formatted(row,v)||'编辑')}</span>${icon('pencil-simple')}</button>`;break
    default: {
      const increment=row.step??(row.type==='DOUBLE'?'any':'1')
      const bounds=`min="${row.min??''}" max="${row.max??''}" step="${increment}"`
      const fine=row.step??(row.type==='DOUBLE' ? Math.min(0.01, (row.max-row.min)/100) : 1)
      const slider=row.min!=null && row.max!=null && row.max>row.min && row.max<=100000
      widget=`${slider?`<input class="slider" type="range" data-slider="${i}" aria-label="${name} 滑块" min="${sliderValue(row,row.min)}" max="${sliderValue(row,row.max)}" step="${fine}" value="${v==null?'':sliderValue(row,v)}">`:''}
        <div class="numeric"><input aria-label="${name}" data-index="${i}" type="number" required ${bounds} value="${v}">${row.unit?`<small>${escapeText(row.unit)}</small>`:''}</div>`
    }
  }
  return `<div class="setting" data-row="${i}">${art}<button class="caption" data-info="${i}" title="${escapeText(hint)}"><b>${name}</b>${info?`<small>${info}</small>`:''}</button><div class="widgets">${widget}</div>${tool('reset-'+i,'重置为 '+escapeText(String(formatted(row,row.default)).slice(0,62)),'arrow-counter-clockwise',v===row.default)}</div>`
}
function refreshState(i) {
  const amount=draft.filter((v,j)=>v!==saved[page][j]).length
  $('#changes').textContent=amount?`已修改 ${amount} 项`:''
  if (!search) $('#summary').textContent=headerText()
  if (i!=null) $(`[data-do="reset-${i}"]`).disabled=draft[i]===currentRows[i].default
  if (page==='video') {
    const flags=new Map(currentRows.flatMap((r,index)=>r.group==='Voxy'?[[r.name,draft[index]]]:[]))
    for (const el of document.querySelectorAll('#rows [data-row]')) {
      const row=currentRows[el.dataset.row]
      if (!row.requires) continue
      const disabled=row.requires.some(key=>!flags.get(key))||!!flags.get(row.disabledBy)
      el.classList.toggle('inactive',disabled)
      for (const field of el.querySelectorAll('.widgets :is(input,button,select)')) field.disabled=disabled
      el.querySelector('[data-do^="reset-"]').disabled=disabled||draft[el.dataset.row]===row.default
    }
  }
  document.querySelectorAll(i==null?'.slider':`[data-slider="${i}"]`).forEach(slider=>{
    slider.style.setProperty('--fill',100*(slider.valueAsNumber-Number(slider.min))/(slider.max-slider.min)+'%')
  })
}
function setRow(i,v,replace=true) {
  draft[i]=v
  if (replace) $(`[data-row="${i}"]`).outerHTML=renderRow(i)
  refreshState(i)
}
function validInput() {
  const bad=$('#rows input:invalid')
  if (bad) {bad.reportValidity();return false}
  return true
}
screenRoot.addEventListener('input',e=>{
  const el=e.target
  if (el.dataset.slider!==undefined) {
    const i=+el.dataset.slider
    const value=currentRows[i].scale==='voxySubdivision'?Math.round(28*(256/28)**(el.valueAsNumber/100)):el.valueAsNumber
    $(`[data-index="${i}"]`).value=value
    setRow(i,value,false)
  } else if (el.dataset.index!==undefined && el.validity.valid) {
    const i=+el.dataset.index
    const slider=$(`[data-slider="${i}"]`)
    if (slider) slider.value=sliderValue(currentRows[i],el.valueAsNumber)
    setRow(i,el.type==='number'?el.valueAsNumber:el.value,false)
  }
})
function editList(index) {
  const r=currentRows[index], value=draft[index]
  const body=`<textarea id="editor" aria-label="${escapeText(r.name)}" rows="${r.type==='TEXT'?1:6}">${escapeText(value)}</textarea>`
  dialog(r.name,`<p>${escapeText(r.desc||r.group)}</p>`+body,action('close','取消')+action('apply','应用','check','primary'))
  $('[data-do="apply"]').onclick=()=>{
    const result=$('#editor').value.trim()
    setRow(index,result);modal.close()
  }
}
function settingAction(target,id) {
  const {group, info, edit, switch:flag}=target.dataset
  if (page==='video' && id==='shaders') {
    $(`[data-group="${groupNames.indexOf('Iris 光影')}"]`).click()
    return
  }
  if (page==='video' && id==='sodiumInfo') {
    showPreview('支持 Sodium','请我们喝杯咖啡！<br>游戏内由 Sodium 打开项目支持页面。')
    return
  }
  if (page==='tree' && id==='grove') {
    if (!validInput()) return
    category=target.dataset.target;renderList()
    $('#groups .active').scrollIntoView({block:'nearest',inline:'nearest'});return
  }
  if (group!==undefined || id==='clear') {
    if (!validInput()) return
    if (group!==undefined) category=groupNames[+group]
    search='';$('#query').value='';renderList()
    $('#groups button.active')?.scrollIntoView({block:'nearest', inline:'nearest'})
  } else if (info!==undefined) describe(currentRows[+info])
  else if (edit!==undefined) editList(+edit)
  else if (flag!==undefined) {
    setRow(+flag,!draft[flag],false)
    target.setAttribute('aria-checked',String(draft[flag]))
  } else if (id.startsWith('reset-')) {
    const i=Number(id.slice(6));setRow(i,currentRows[i].default)
  } else if (id==='resetGroup') {
    const selected=getFiltered()
    ask('恢复默认设置',`将当前显示的 ${selected.length} 项恢复为模组默认值，保存后生效。`,'重置',()=>{
      for (const i of selected) draft[i]=currentRows[i].default
      renderList(true)
    })
  } else if (id==='save' && validInput()) {
    saved[page]=draft.slice();storeChanges();draft=null;go(parentPage());notice('已保存到本次预览')
  }
}
