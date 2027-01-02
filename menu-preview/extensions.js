// 预览使用原按钮节点重新排版，保留点击处理、可用状态和注册顺序。
const extensionButtons=new Map()
function layoutExtensionButtons() {
  const slot=$('#extension-slot')
  if (!slot) return
  const buttons=[...(extensionButtons.get(page)?.values()||[])]
  slot.hidden=!buttons.length
  if (!buttons.length) return slot.replaceChildren()
  if (page==='optionsHub'||page==='create') {
    slot.replaceChildren(...buttons)
  } else {
    slot.innerHTML=`<button type="button" popovertarget="addon-panel">${icon('dots-three')}更多模组</button><div id="addon-panel" popover></div>`
    $('#addon-panel').append(...buttons)
  }
}
window.wayfaringMenus={
  registerButton(screen,id,button) {
    if (!id||!(button instanceof HTMLButtonElement)) throw new TypeError('请提供按钮 ID 和按钮元素')
    if (!extensionButtons.has(screen)) extensionButtons.set(screen,new Map())
    const entries=extensionButtons.get(screen)
    entries.set(id,button)
    if (page===screen) layoutExtensionButtons()
    return ()=>{
      if (entries.get(id)!==button) return
      entries.delete(id)
      if (page===screen) layoutExtensionButtons()
    }
  }
}
function registerOptionButtons() {
  for (const [name,glyph] of [['StutterFix','speedometer'],['Spark','chart-bar']]) {
    const button=document.createElement('button')
    button.innerHTML=`${icon(glyph)}<b>${name==='Spark'?'Spark 性能分析':name}</b>${icon('caret-right')}`
    button.onclick=()=>go('options',name)
    window.wayfaringMenus.registerButton('optionsHub',name,button)
  }
}

const modShortcuts={
  roadweaver:'road', streamsreflowing:'river', plaincraft_great_wall:'wall', tanshugetrees:'tree',
  'plaincraft-worldgen-config-menu':'terrain','plaincraft-autotune':'auto','plaincraft-chunky-autogen':'chunk',
  stutterfix:'StutterFix',spark:'Spark',plaincraft_spark_config_menu:'Spark',
  sodium:'常规','sodium-extra':'Sodium Extra · 动画',iris:'Iris 光影',betterbiomeblend:'Better Biome Blend',
  seleafculling:'LeafCulling',kerria:'Kerria',moreculling:'More Culling',voxy:'Voxy'
}
const videoModules=new Map(clientMods.filter(([id])=>modShortcuts[id]).map(([id,name,version])=>[modShortcuts[id],{name,version}]))
function videoProvider(group) {
  if (['品质','性能','高级'].includes(group)) return videoModules.get('常规')
  if (group.startsWith('Sodium Extra')) return videoModules.get('Sodium Extra · 动画')
  return videoModules.get(group)
}
function videoSummary() {
  return ['常规','Iris 光影','Sodium Extra · 动画'].map(videoProvider).filter(Boolean)
    .map(mod=>`${mod.name} ${mod.version.split('+')[0]}`).join('　·　')
}
function modMenu() {
  dialog('模组菜单',`<div class="mod-filter"><label class="search">${icon('magnifying-glass')}<input type="search" id="mod-filter" aria-label="搜索模组" placeholder="搜索名称或模组 ID"></label>
    <span id="mod-count"></span></div><div class="jump mod-links">${menuLinks([...Object.keys(existing),...modules])}</div>
    <div class="mod-catalogue scroll"></div>`)
  const input=$('#mod-filter')
  const catalogue=$('.mod-catalogue')
  function filter() {
    const query=normal(input.value)
    $('.mod-links').hidden=!!query
    const matches=clientMods.filter(([id,name])=>{
      const key=modShortcuts[id]
      return normal([id,name,existing[key]?.[0],themes[key]?.[0],key].join(' ')).includes(query)
    })
    $('#mod-count').textContent=`${matches.length} / ${clientMods.length}`
    catalogue.innerHTML=matches.map(([id,name,version])=>{
      const key=modShortcuts[id]
      const label=`<span><b>${escapeText(name)}</b><small>${escapeText(id)} · ${escapeText(version)}</small></span>`
      if (existing[key]) return `<a href="${singleMenuUrl(key)}" target="_blank" rel="noopener">${label}${icon('arrow-up-right')}</a>`
      if (key) return `<button data-config="${escapeText(key)}">${label}${icon('gear-six')}</button>`
      return `<div>${label}</div>`
    }).join('')||'<div class="empty">没有找到模组</div>'
    catalogue.scrollTop=0
  }
  catalogue.onclick=e=>{
    const key=e.target.closest('button')?.dataset.config
    if (!key) return
    modal.close()
    if (modules.includes(key)) go(key)
    else go(optionGroups.includes(key)?'options':'video',key)
  }
  input.oninput=filter
  filter()
  input.focus()
}
