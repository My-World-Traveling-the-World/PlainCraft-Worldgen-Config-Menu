const tea = $('#tea')
const zoom = $('#tea-zoom')
const supportArt = 'src/main/resources/assets/wayfaring_menu/textures/gui/support/'
const channels = {
  wx: {name: '微信', file: 'wechat', width: 1300, x: 313, y: 398, side: 673},
  ali: {name: '支付宝', file: 'alipay', width: 1260, x: 207, y: 669, side: 845},
  afd: {name: '爱发电', file: 'afdian', width: 720, x: 235, y: 507, side: 246}
}
let payment = channels.wx

function addSupportEntry() {
  const button = document.createElement('button')
  button.id = 'tea-entry'
  button.title = '请作者喝杯奶茶'
  button.setAttribute('aria-haspopup', 'dialog')
  button.innerHTML = `<img src="${supportArt}cup.png" alt=""><span>${button.title}</span>`
  button.onclick = () => {
    selectPayment('wx')
    $('#copy-group').innerHTML = `${icon('copy')}复制群号`
    tea.showModal()
    tea.scrollTop = 0
    $('.letter-copy').scrollTop = 0
  }
  $('#bar .overview').before(button)
}

function displayCode(img, channel, original = false) {
  img.src = supportArt + channel.file + '.png'
  img.alt = channel.name + (original ? '原图' : '二维码')
  img.removeAttribute('style')
  if (original) return
  // Use the same source rectangle as the client, scaled relative to its square container.
  const percent = pixels => `${100 * pixels / channel.side}%`
  Object.assign(img.style, {
    position: 'absolute', width: percent(channel.width), maxWidth: 'none',
    top: percent(-channel.y), left: percent(-channel.x)
  })
}

function selectPayment(id) {
  payment = channels[id]
  for (const button of tea.querySelectorAll('.tea-tabs button')) {
    button.setAttribute('aria-pressed', String(button.id === id))
  }
  displayCode($('#qr img'), payment)
  $('#qr').setAttribute('aria-label', '放大' + payment.name + '二维码')
  $('.code-caption span').textContent = payment.name + '扫码赞助'
}

function enlarge(channel, original = false) {
  displayCode($('#zoom-back img'), channel, original)
  zoom.classList.toggle('original', original)
  zoom.showModal()
}

for (const id of Object.keys(channels)) {
  document.getElementById(id).onclick = () => selectPayment(id)
}
$('#qr').onclick = () => enlarge(payment)
$('#poster').onclick = () => enlarge(payment, true)
$('#group-qr').onclick = () => enlarge({name: '云游四海交流群', file: 'group'}, true)
$('#copy-group').onclick = async () => {
  try {
    await navigator.clipboard.writeText('860236044')
    $('#copy-group').textContent = '已复制'
  } catch {
    $('#copy-group').textContent = '860236044'
  }
}
$('.back-home').onclick = () => tea.close()
$('#zoom-back').onclick = () => zoom.close()
for (const pane of [tea, zoom]) {
  pane.querySelector('.tea-close').onclick = () => pane.close()
  pane.addEventListener('click', event => {
    event.stopPropagation()
    if (event.target !== pane) return
    const bounds = pane.getBoundingClientRect()
    if (event.clientX < bounds.left || event.clientX > bounds.right ||
        event.clientY < bounds.top || event.clientY > bounds.bottom) pane.close()
  })
}
tea.addEventListener('close', () => syncSlideshow())
