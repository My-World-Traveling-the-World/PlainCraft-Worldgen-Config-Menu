// 对应游戏中的选包器。列表从上往下显示，越靠上优先级越高。
const packPreview = (() => {
  const storageKey='wayfaring-preview-packs-v1'
  const original=packLoadOrder.slice().reverse()
  const builtIns=[
    ['voicechat:black','语音聊天 · 黑色图标'],['voicechat:classic','语音聊天 · 经典图标'],
    ['clientsort:dark','ClientSort 深色模式'],['fastmove:alt-slide-animation','FastMove · 滑行动画'],
    ['programmer_art','程序员美术'],['high_contrast','高对比度']
  ]
  const titles=new Map([...builtIns,
    ['$polymer-resources','Polymer Resources'],['vanilla','原版'],['fabric','Fabric 模组资源'],
    ['continuity:glass_pane_culling_fix','Glass Pane Culling Fix'],['continuity:default','Continuity · 默认'],
    ['minecraft:udpresencefootsteps','Presence Footsteps'],['serilum_mod_translations','Serilum 模组翻译']
  ])
  const ids=[...builtIns.map(([key])=>key),...availableFiles,...original]
  const locked=id=>id==='vanilla'||id==='$polymer-resources'
  const name=id=>titles.get(id)||id.replace(/^file\//,'').replace(/§./g,'')
  let savedOrder=original.slice(), order, query, dragged, side='selected'
  try {
    const list=JSON.parse(sessionStorage.getItem(storageKey))
    if (Array.isArray(list) && list[0]===original[0] && list.at(-1)==='vanilla' && list.includes('fabric')
      && new Set(list).size===list.length && list.every(id=>ids.includes(id))) savedOrder=list
  } catch {}
  const dirty=()=>page==='resourcePacks' && (order.length!==savedOrder.length || order.some((id,i)=>id!==savedOrder[i]))

  function command(kind,label,glyph,disabled=false) {
    return `<button class="tool" data-pack-action="${kind}" aria-label="${label}" title="${label}" ${disabled?'disabled':''}>${icon(glyph)}</button>`
  }
  function entry(id) {
    const i=order.indexOf(id), active=i>=0, fixed=locked(id), movable=active&&!fixed&&!query
    const file=id.startsWith('file/')
    const description=packDescriptions[id] || (file?'本地资源包':id==='$polymer-resources'?'服务器资源包':`内置 · ${id}`)
    const sprite=packIcons[id]??packIcons.missing
    const source=packIconProviders[id]?`${packIconProviders[id]} 模组图标`:sprite===packIcons.missing?'默认资源包图标':'资源包图标'
    let buttons=command('enable','启用','plus')
    if (fixed) buttons=`<span title="固定位置" aria-label="固定位置">${icon('lock-simple')}</span>`
    else if (active) buttons=command('up','上移','caret-up',!movable||i<=1)+command('down','下移','caret-down',!movable||i>=order.length-2)+command('disable','停用','x',id==='fabric')
    return `<li data-pack="${ids.indexOf(id)}" draggable="${movable}" tabindex="0" aria-label="${escapeText(name(id))}">
      <span class="pack-art" style="--col:${sprite%8};--row:${Math.floor(sprite/8)}" role="img" aria-label="${source}" title="${source}"></span>
      <div class="pack-label"><b title="${escapeText(name(id))}">${escapeText(name(id))}</b><small title="${escapeText(description)}">${active?`${i+1}　`:''}${escapeText(description)}</small></div>
      <div class="pack-buttons">${buttons}</div></li>`
  }
  function refresh(focusId) {
    const open=ids.filter(id=>!order.includes(id))
    for (const [key,list] of [['available',open],['selected',order]]) {
      const root=$(`#${key}`)
      const visible=list.filter(id=>normal(name(id)+' '+id).includes(query))
      $(`[data-side="${key}"] small`).textContent=query?`${visible.length} / ${list.length}`:list.length
      const y=root.scrollTop
      root.innerHTML=visible.length?visible.map(entry).join(''):'<li class="empty">没有匹配的资源包</li>'
      root.scrollTop=y
    }
    $('#priority').textContent=query?'清除搜索后可调整顺序':'顶部优先覆盖 · 拖动或用 Alt + ↑ ↓ 调序'
    $('[data-do="restorePacks"]').disabled=order.join()===original.join()
    if (focusId) {
      const row=$(`[data-pack="${ids.indexOf(focusId)}"]`)
      row?.focus({preventScroll:true})
      row?.scrollIntoView({block:'nearest'})
    }
  }
  function move(id,to) {
    const i=order.indexOf(id)
    if (query||i<1||to<1||to>=order.length-1||locked(id)||i===to) return
    order.splice(i,1)
    order.splice(to,0,id)
    refresh(id)
  }
  function change(id,operation) {
    if (locked(id)) return
    const i=order.indexOf(id)
    if (operation==='enable' && i<0) order.splice(1,0,id)
    else if (operation==='disable' && i>=0 && id!=='fabric') order.splice(i,1)
    else if (operation==='up'||operation==='down') return move(id,i+(operation==='up'?-1:1))
    else return
    refresh(id)
    notice(`${name(id)} 已${i<0?'启用':'停用'}`)
  }
  function sortEvents(list) {
    list.onkeydown=e=>{
      if (!e.altKey||!['ArrowUp','ArrowDown'].includes(e.key)) return
      const row=e.target.closest('[data-pack]')
      if (!row) return
      e.preventDefault()
      change(ids[row.dataset.pack],e.key==='ArrowUp'?'up':'down')
    }
    list.ondragstart=e=>{
      const row=e.target.closest('[draggable=true]')
      if (!row) return e.preventDefault()
      dragged=ids[row.dataset.pack]
      e.dataTransfer.effectAllowed='move'
      e.dataTransfer.setData('text/plain',dragged)
    }
    function clear() {
      list.querySelector('.drop-before,.drop-after')?.classList.remove('drop-before','drop-after')
    }
    function insertion(e) {
      const row=e.target.closest('[data-pack]')
      if (!row||!dragged) return
      e.preventDefault()
      const bounds=row.getBoundingClientRect()
      const index=order.indexOf(ids[row.dataset.pack])
      const after=index===0 || (index!==order.length-1 && e.clientY>bounds.top+bounds.height/2)
      return {row,after,index:index+(after?1:0)}
    }
    list.ondragover=e=>{
      clear()
      const target=insertion(e)
      if (!target) return
      target.row.classList.add(target.after?'drop-after':'drop-before')
      const bounds=list.getBoundingClientRect()
      if (e.clientY<bounds.top+30) list.scrollTop-=12
      if (e.clientY>bounds.bottom-30) list.scrollTop+=12
    }
    list.ondragleave=clear
    list.ondragend=()=>{dragged=null;clear()}
    list.ondrop=e=>{
      clear()
      const target=insertion(e)
      if (!target) return
      move(dragged,target.index-(order.indexOf(dragged)<target.index?1:0))
      dragged=null
    }
  }
  function render() {
    query='';dragged=null;order=savedOrder.slice()
    screenRoot.innerHTML=`<section class="frame packs" data-pane="${side}">
      <div class="title"><h1>资源包</h1>${searchBox('搜索资源包')}</div>
      <div class="pack-tabs"><button data-side="available">${icon('package')}可用 <small></small></button>
        <button data-side="selected">${icon('stack')}已启用 <small></small></button></div>
      <div class="pack-columns"><ul class="scroll" id="available" aria-label="可用资源包"></ul><ul class="scroll" id="selected" aria-label="已启用资源包"></ul></div>
      <div id="priority"></div>
      <footer>${action('packFolder','打开包文件夹','folder-open','quiet')}${action('restorePacks','恢复原顺序','arrow-counter-clockwise','quiet')}
        <div class="grow"></div>${action('back','取消')}${action('applyPacks','完成','check','primary')}</footer></section>`
    $('#query').oninput=e=>{query=normal(e.target.value);refresh()}
    $('.packs').onclick=e=>{
      const btn=e.target.closest('button')
      if (!btn) return
      if (btn.dataset.side) {
        side=btn.dataset.side
        $('.packs').dataset.pane=side
      }
      if (btn.dataset.packAction) change(ids[btn.closest('[data-pack]').dataset.pack],btn.dataset.packAction)
      if (btn.dataset.do==='packFolder') dialog('资源包文件夹',`<p>resourcepacks /</p><ul class="files">${ids.filter(id=>id.startsWith('file/')).map(id=>`<li>${escapeText(name(id))}</li>`).join('')}</ul>`)
      if (btn.dataset.do==='restorePacks') ask('恢复原始列表？','将恢复预览开始时的启用状态和优先级。','恢复',()=>{order=original.slice();refresh()})
      if (btn.dataset.do==='applyPacks') {
        savedOrder=order.slice()
        try {sessionStorage.setItem(storageKey,JSON.stringify(savedOrder))} catch {}
        go('optionsHub')
        notice('资源包顺序已保存到本次预览')
      }
    }
    sortEvents($('#selected'))
    refresh()
  }
  return {render,dirty,discard(){order=savedOrder.slice()}}
})()
