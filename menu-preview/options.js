// 游戏选项使用演示数值。各模组单独提供菜单数据。
{
  let settings = []
  function section(group, entries) {
    for (const [name, value, domain, upper, unit = ''] of entries) {
      const item = {group, name, id: group + '/' + name, value, default: value, unit}
      if (typeof value === 'boolean') item.type = 'BOOLEAN'
      else if (Array.isArray(domain)) {
        item.type = 'ENUM'
        item.choices = Object.fromEntries(domain.map(v => [v, v]))
      } else if (typeof value === 'number') {
        Object.assign(item, {type:'INT', min:domain, max:upper})
      } else item.type = 'TEXT'
      settings.push(item)
    }
  }
  const quality = ['流畅','高品质','极佳']
  const voice = ['主音量','音乐','唱片机和音符盒','天气','方块','敌对生物','友好生物','玩家','环境音效','语音']
  section('音乐和声音', [
    ...voice.map((v,i) => [v, i === 1 ? 40 : 100, 0, 100, '%']),
    ['声音设备','系统默认',['系统默认','扬声器','耳机']], ['方向性音频',false], ['显示字幕',false]
  ])
  section('按键控制', [
    ['自动跳跃',false],['鼠标灵敏度',100,0,200,'%'],['反转鼠标',false],['原始输入',true],['滚轮灵敏度',100,1,200,'%'],
    ...Object.entries({'前进':'W','后退':'S','向左平移':'A','向右平移':'D','跳跃':'Space','潜行':'Shift','疾跑':'Control','物品栏':'E','丢弃物品':'Q','聊天':'T','切换视角':'F5','区块预生成':'P'})
  ])
  section('自定义皮肤', [['主手','右手',['右手','左手']],...['披风','上衣','左袖','右袖','左裤腿','右裤腿','帽子'].map(s => [s,true])])
  section('聊天设置', [['聊天','显示',['显示','仅命令','隐藏']],['颜色',true],['网页链接',true],['打开链接前询问',true],['不透明度',100,10,100,'%'],['文字背景',50,0,100,'%'],['聊天缩放',100,10,100,'%'],['聊天宽度',100,0,100,'%'],['显示时间戳',false],['命令建议',true]])
  section('语言', [['游戏语言','简体中文',['简体中文','繁體中文','English (US)','日本語','한국어','Français','Deutsch','Español']],['强制使用 Unicode 字体',false]])
  section('辅助功能设置', [['朗读功能','关闭',['关闭','全部','聊天','系统']],['显示字幕',false],['高对比度',false],['潜行','按住',['按住','切换']],['疾跑','按住',['按住','切换']],['屏幕扭曲效果',100,0,100,'%'],['视场变化效果',100,0,100,'%'],['受伤倾斜',100,0,100,'%'],['闪电闪光',true],['闪烁文字',true]])
  section('在线选项', [['Realms 通知',true],['允许服务器列出我',true],['仅显示安全聊天',false]])
  section('遥测数据', [['发送可选数据',false]])
  section('StutterFix', [['工作线程数',16,1,32],['工作线程优先级下调',0,0,9],['渲染线程优先级',10,1,10],['服务端线程优先级',6,1,10],['移除渲染线程让步',true]])
  section('Spark', [['后台持续性能分析',false]])
  menus.options = settings
  // 视频独立草稿。这里只展示模组页面的常用控件，游戏内由各页面管理选项和联动。
  settings = []
  section('常规', [
    ['渲染距离',6,2,64,'区块'],['模拟距离',6,5,32,'区块'],['亮度',50,0,100,'%'],
    ['界面尺寸','自动',['自动','1','2','3','4']],['全屏',false],['垂直同步',false],
    ['最大帧率',260,10,260,'FPS'],['视角摇晃',true],['攻击指示器','十字准星',['关闭','十字准星','快捷栏']],['自动保存指示器',true]
  ])
  section('品质', [
    ['画面品质','高品质',quality],['云','关闭',['关闭','流畅','高品质']],['天气','默认',['默认','流畅','高品质']],
    ['树叶','默认',['默认','流畅','高品质']],['粒子效果','全部',['全部','少量','最少']],['平滑光照',true],
    ['实体阴影',true],['实体渲染距离',100,50,500,'%'],['多级渐远纹理',4,0,4],['暗角',true]
  ])
  section('性能', [['区块构建线程',16,0,32],['仅更新可见动画纹理',true],['实体剔除',true],['雾遮挡剔除',true],['方块面剔除',true]])
  section('高级', [['提前渲染帧数',5,0,9],['高级暂存缓冲区',true],['内存跟踪',false]])
  section('Better Biome Blend', [['生物群系过渡半径',0,0,15,'格']])
  section('Iris 光影', [
    ['启用光影',true],['光影包','photon_v1.3b.zip',['Bliss-Shader-Unstable.zip','BSL_v10.1.1.zip','Eclipse-Shader-Unstable.zip','I Like Vanilla v1.2.0b.zip','iterationRP Alpha 0.8.23..zip','photon_v1.3b.zip','Revoxelation Alpha Build 36.zip']],
    ['最大阴影距离',32,0,64,'区块'],['调试选项',false]
  ])
  section('Kerria', [['启用 Kerria',true],['快速上传',true],['快速上传光照纹理',true],['缓存',true]])
  section('LeafCulling', [['树叶剔除品质','实心',['实心','透明']],['距离剔除',false],['剔除距离',64,0,256,'格'],['剔除相邻方块',false]])
  section('More Culling', [['云剔除',true],['告示牌文字剔除',true],['降雨剔除',true],['物品展示框地图剔除',true],['画作剔除',true]])
  section('Sodium Extra · 动画', ['动画','水','熔岩','火焰','传送门','方块动画','幽匿感测体'].map(v=>[v,true]))
  section('Sodium Extra · 粒子', [['粒子',true],['雨滴飞溅',true],['方块破碎',true],['挖掘粒子',true]])
  section('Sodium Extra · 细节', ['天空','太阳','月亮','星星','雨雪','生物群系颜色','天空颜色'].map(v=>[v,true]))
  section('Sodium Extra · 渲染', [['光照更新',true],['物品展示框',true],['盔甲架',true]])
  section('Sodium Extra · 其他', [['显示帧率',false]])
  const v=voxySnapshot
  // Voxy 的菜单把内部距离乘 16 取整，滑块上每步显示 2 个区块。
  const distance=2*Math.round(v.section_render_distance*16)
  const voxyStart=settings.length
  section('Voxy', [
    ['启用 Voxy',v.enabled],
    ['服务线程',v.service_threads,1,physicalCores],
    ['使用钠的线程',!v.dont_use_sodium_builder_threads],
    ['区块转换',v.ingest_enabled],
    ['渲染',v.enable_rendering],
    ['细分大小的像素数²',v.sub_division_size,28,256,'px²'],
    ['渲染距离',distance,20,2048,'区块'],
    ['启用环境雾',v.use_environmental_fog],
    ['SSAO 模式',v.ssao_mode.toUpperCase(),['AUTO','BASIC','BETTER','BEST']],
    ['自适应云距',v.adapt_cloud_distance],['云距',v.cloud_distance,0,1024,'区块'],
    ['雾强度',Math.round(v.fog_intensity*100),0,100,'%'],['雾密度',Math.round(v.fog_density*100),0,100,'%'],
    ['天空雾距离',v.sky_fog_distance,0,1024,'区块']
  ])
  const voxyRows=Object.fromEntries(settings.slice(voxyStart).map(row=>[row.name,row]))
  voxyRows['启用 Voxy'].section='Voxy 常规'
  voxyRows['渲染'].section='Voxy 渲染'
  voxyRows['雾强度'].section='Voxy 雾效'
  voxyRows['渲染距离'].step=2
  voxyRows['服务线程'].desc=`本机 ${physicalCores} 个物理核心`
  voxyRows['使用钠的线程'].desc='与钠共享区块构建线程'
  voxyRows['使用钠的线程'].id='Voxy/useSodiumBuilderThreads'
  voxyRows['细分大小的像素数²'].scale='voxySubdivision'
  for (const row of Object.values(voxyRows)) {
    if (row.name==='启用 Voxy') continue
    row.requires=['启用 Voxy']
    if (['服务线程','使用钠的线程','区块转换','渲染'].includes(row.name)) continue
    row.requires.push('渲染')
  }
  voxyRows['云距'].disabledBy='自适应云距'
  menus.video=settings
  const rules = []
  for (const [group, items] of Object.entries({
    玩家:['死亡后保留物品栏','立即重生','自然生命恢复','摔落伤害','火焰伤害','冰冻伤害','溺水伤害','启用鞘翅移动检查'],
    生物:['生成生物','生物破坏地形','生物掉落战利品','生成幻翼','生成流浪商人','生成巡逻队','开启袭击'],
    世界:['昼夜更替','天气更替','火焰蔓延','方块掉落','实体掉落','旁观者生成区块','无限水源','无限熔岩源'],
    聊天:['显示死亡消息','发送命令反馈','显示进度消息','命令方块输出']
  })) {
    for (const name of items) {
      const value = !['死亡后保留物品栏','立即重生','无限熔岩源'].includes(name)
      rules.push({id:name, group, name, type:'BOOLEAN', value, default:value})
    }
  }
  for (const [name,value] of [['随机刻速度',3],['出生范围',10],['最大实体挤压数',24],['最大命令连锁长度',65536]]) {
    rules.push({id:name,group:'世界',name,value,default:value,type:'INT',min:0,max:2147483647})
  }
  menus.rules = rules
}
