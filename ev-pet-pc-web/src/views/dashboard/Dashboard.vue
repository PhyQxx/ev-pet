<template>
  <div class="dashboard-page">
    <div class="welcome-bar">
      <div><span class="eyebrow">COZY GARDEN · 小岛日记</span><h1>你好，{{ userInfo?.nickname || '小主人' }}！</h1><p>今天也和你的伙伴一起度过温暖的时光。</p></div>
      <button class="primary" @click="$router.push('/chat')"><EvIcon name="chat" />新建对话</button>
    </div>

    <div class="hero-grid">
      <section class="pet-scene" aria-label="我的小岛">
        <div class="sun" aria-hidden="true"></div><div class="hill hill-one" aria-hidden="true"></div><div class="hill hill-two" aria-hidden="true"></div>
        <svg class="leaf leaf-left" viewBox="0 0 150 150" aria-hidden="true"><path d="M75 150q10-65-40-102 57 18 40 102M80 150q-12-56 54-87-13 55-54 87M76 150Q10 119 0 70q46 16 76 80" fill="#6ca083"/></svg>
        <svg class="leaf leaf-right" viewBox="0 0 150 150" aria-hidden="true"><path d="M75 150q10-65-40-102 57 18 40 102M80 150q-12-56 54-87-13 55-54 87M76 150Q10 119 0 70q46 16 76 80" fill="#95b881"/></svg>
        <div class="pet-meta"><span class="eyebrow">我的小岛</span><div class="pet-name-row"><h2>{{ petInfo?.name || '我的宠物' }}</h2><span v-if="petInfo?.level != null" class="level">Lv.{{ petInfo.level }}</span></div>
          <p>{{ stageText }} <span v-if="petInfo">· {{ moodText }}</span></p>
          <div class="xp" v-if="petInfo?.exp != null"><span>进化经验 {{ petInfo.exp }}<template v-if="expTarget"> / {{ expTarget }}</template><template v-else> · 已进化</template></span><div class="bar"><i :style="{width: expProgress + '%'}"></i></div></div>
        </div>
        <div class="pet-character"><PetArt :alt="petInfo?.name || '小福'"/></div><span class="pet-bubble">今天也要开心呀！</span>
        <div class="scene-footer"><span><i class="online" :class="{ offline: !petInfo }"></i>{{ petInfo ? '宠物已加载' : '宠物状态待加载' }}</span><button class="quiet" @click="$router.push('/studio')"><EvIcon name="shirt" />装扮</button></div>
      </section>
      <section class="ev-card tasks-card"><div class="heading"><h3>今日任务</h3><span class="pill">示例进度</span></div><div class="task-progress"><i :style="{ width: dailyTasks.filter(t => t.status === 'done').length / dailyTasks.length * 100 + '%' }"></i></div>
        <div v-for="task in dailyTasks" :key="task.id" class="task"><span class="task-icon"><EvIcon :name="task.icon"/></span><div><b>{{ task.name }}</b><small>奖励 {{ task.reward }} 金币</small></div><span class="task-status" :class="task.status"><EvIcon v-if="task.status === 'done'" name="check" />{{ task.statusText }}</span></div>
        <p class="hint">当前任务为原有展示数据，尚未接入任务进度接口。</p>
      </section>
    </div>

    <div class="details-grid">
      <section class="ev-card states"><div class="heading"><h3>宠物状态</h3><span class="pill">{{ petInfo ? moodText : '待加载' }}</span></div>
        <div v-for="attr in attributes" :key="attr.name" class="attr-row"><span><EvIcon :name="attr.icon"/>{{ attr.name }}</span><div class="bar"><i :class="attr.color" :style="{width: (attr.value ?? 0) + '%'}"></i></div><b>{{ attr.value ?? '—' }}</b></div>
        <p v-if="petInfo?.fullness != null && petInfo.fullness < 60" class="hint warning">小伙伴有一点饿了，记得喂食哦。</p><p v-else class="hint">每天一点照料，陪伴慢慢成长。</p>
      </section>
      <section class="ev-card care"><div class="heading"><h3>快捷照料</h3><span class="hint">每日陪伴</span></div><div class="quick-actions">
        <button v-for="action in careActions" :key="action.type" class="quick-btn" @click="doAction(action.type)" :disabled="loading"><span class="action-icon"><EvIcon :name="action.icon"/></span><b>{{ action.label }}</b><small>{{ action.hint }}</small></button>
      </div></section>
      <section class="ev-card mood-card"><div class="heading"><h3>近 7 天心情</h3><span class="hint">示例趋势</span></div><div class="plot"><div v-for="(value,i) in moodData" :key="i"><div class="chartcolumn"><i :style="{height:value+'%'}"></i></div><small>{{ moodLabels[i] }}</small></div></div><p class="hint">历史数据接口尚未接入。</p></section>
    </div>

    <div class="stats-grid"><section v-for="stat in stats" :key="stat.label" class="ev-card stat-card"><span class="stat-icon"><EvIcon :name="stat.icon"/></span><div><small>{{ stat.label }}</small><strong>{{ stat.value ?? '—' }}</strong></div></section></div>
    <div class="extras-grid">
      <section class="ev-card extra"><EvIcon name="chat"/><div><h3>和{{ petInfo?.name || '宠物' }}聊聊</h3><p>随时倾听，陪你度过每一天。</p></div><button class="primary" @click="$router.push('/chat')">开始对话</button></section>
      <section class="ev-card extra"><EvIcon name="coin"/><div><h3>金币余额 {{ userInfo?.gold ?? 0 }}</h3><p>发现更多好物。</p></div><button class="quiet" @click="$router.push('/shop')">前往商店 <EvIcon name="arrow"/></button></section>
      <section class="ev-card extra"><EvIcon name="award"/><div><h3>成就进度</h3><p>记录每一段成长。</p></div><button class="quiet" @click="$router.push('/achievement')">查看 <EvIcon name="arrow"/></button></section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import EvIcon from '../../components/EvIcon.vue'
import PetArt from '../../components/PetArt.vue'
import { ElMessage } from 'element-plus'
import { useUserStore, usePetStore } from '../../store'
import { pet as petApi, work as workApi } from '../../api'

const userStore = useUserStore()
const petStore = usePetStore()
const loading = ref(false)

const petInfo = computed(() => petStore.petInfo)
const userInfo = computed(() => userStore.userInfo)

const moodText = computed(() => {
  const m = petInfo.value?.mood
  if (m == null) return "状态待加载"
  if (m >= 80) return '很开心'; if (m >= 60) return '开心'
  if (m >= 40) return '一般'; if (m >= 20) return '有点难过'; return '很不开心'
})

const stageText = computed(() => {
  const s = petInfo.value?.stage
  if (s == null) return '阶段待加载'
  return s === 1 ? '幼年期' : s === 2 ? '成长期' : '活泼期'
})

const moodData = ref([85, 72, 90, 68, 78, 92, 88])
const moodLabels = ['4/9', '4/10', '4/11', '4/12', '4/13', '4/14', '4/15']

const dailyTasks = ref([
  { id: 1, icon: 'feed', name: '喂食宠物 3 次',    reward: 20, iconColor: 'food',    status: 'done',    statusText: '已完成' },
  { id: 2, icon: 'chat', name: '和宠物聊天 5 次',  reward: 30, iconColor: 'chat',    status: 'done',    statusText: '已完成' },
  { id: 3, icon: 'play', name: '陪玩 1 次',        reward: 50, iconColor: 'play',    status: 'active',  statusText: '进行中' },
  { id: 4, icon: 'star', name: '分享宠物到社交平台', reward: 100, iconColor: 'share',  status: 'pending', statusText: '待完成' },
  { id: 5, icon: 'bath', name: '清洁宠物 1 次',    reward: 15, iconColor: 'clean',   status: 'pending', statusText: '待完成' },
])

const expTarget = computed(() => petInfo.value?.stage === 1 ? 100 : petInfo.value?.stage === 2 ? 500 : null)
const expProgress = computed(() => expTarget.value ? Math.min(100, Math.max(0, (petInfo.value?.exp ?? 0) / expTarget.value * 100)) : 100)
const stats = computed(() => [
  { icon: 'coin', label: '金币余额', value: userInfo.value?.gold },
  { icon: 'star', label: '经验值', value: userInfo.value?.exp },
  { icon: 'chat', label: '对话次数', value: petInfo.value?.chatCount },
  { icon: 'paw', label: '宠物等级', value: petInfo.value?.level }
])
const attributes = computed(() => [
  { icon: 'bolt', name: '体力', value: petInfo.value?.health, color: 'health' },
  { icon: 'feed', name: '饱食', value: petInfo.value?.fullness, color: 'fullness' },
  { icon: 'heart', name: '心情', value: petInfo.value?.mood, color: 'mood' }
])
const careActions = [
  { icon: 'feed', label: '喂食', type: 'feed', hint: '饱食 +20' },
  { icon: 'bath', label: '清洁', type: 'bath', hint: '体力 +20' },
  { icon: 'play', label: '陪玩', type: 'play', hint: '心情 +20' },
  { icon: 'work', label: '打工', type: 'work', hint: '查看可用工作' }
]
const actionMap = {
  feed: { api: 'feed', msg: '喂食成功~' },
  bath: { api: 'bath', msg: '清洁完成~' },
  play: { api: 'play', msg: '好开心~' },
}

const doAction = async (type) => {
  if (loading.value) return
  loading.value = true
  try {
    if (type === 'work') {
      const info = await workApi.getInfo()
      const available = info?.records?.find(r => r.status === 'available')
      if (available) {
        await workApi.start(available.id)
        ElMessage.success('打工完成，获得金币！')
      } else {
        ElMessage.info('暂无可用工作')
      }
      return
    }
    const { api, msg } = actionMap[type]
    const data = await petApi[api]()
    petStore.$patch({ petInfo: data })
    ElMessage.success(msg)
  } catch {
    ElMessage.error('操作失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const data = await petApi.getInfo()
    petStore.$patch({ petInfo: data })
  } catch (err) {
    console.error('load pet info error', err)
  }
})
</script>
<style scoped>
.dashboard-page{display:flex;flex-direction:column;gap:16px}.welcome-bar{display:flex;justify-content:space-between;align-items:center;gap:15px;margin-bottom:2px}.eyebrow{font-size:11px;color:#367d62;font-weight:750;letter-spacing:1.4px}.welcome-bar h1{font-family:"Songti SC","PingFang SC",serif;color:var(--text);font-size:36px;font-weight:750;letter-spacing:-1px;line-height:1.3;margin:5px 0}.welcome-bar p,.pet-meta p,.extra p{font-size:13px;color:var(--text-muted)}.primary{display:inline-flex;align-items:center;justify-content:center;gap:8px;padding:11px 16px;border-radius:10px;border:0;background:var(--primary);color:#fff;font-weight:650;font-size:13px;white-space:nowrap;cursor:pointer}.primary:hover{background:var(--primary-dark)}
.hero-grid{display:grid;grid-template-columns:minmax(0,1.9fr) minmax(0,1fr);gap:16px}.pet-scene{position:relative;isolation:isolate;min-height:400px;border:1px solid #cbdcc3;background:#d9edce;border-radius:24px;overflow:hidden;display:flex;flex-direction:column}.pet-meta{position:relative;z-index:2;padding:28px 30px;max-width:50%}.pet-name-row{display:flex;align-items:center;gap:11px;margin:6px 0}.pet-name-row h2{font-size:38px;line-height:1.2;letter-spacing:-1px;overflow-wrap:anywhere;color:#254d3d}.level{font-size:12px;border-radius:20px;background:#367d62;color:white;padding:2px 9px;white-space:nowrap;font-weight:700}.xp{font-size:12px;font-weight:650;margin-top:20px;color:#254d3d;max-width:180px}.bar{height:8px;background:#dfe7d9;border-radius:30px;overflow:hidden}.bar i{display:block;height:100%;border-radius:inherit;background:var(--primary);transition:width .25s ease}.xp .bar{margin-top:6px;background:#b9d4b1}.sun{position:absolute;width:84px;height:84px;right:35%;top:34px;border-radius:50%;background:#fff1bd;z-index:-1}.hill{position:absolute;left:-38%;bottom:-24px;width:110%;height:43%;border-radius:80% 70% 0 0;background:#a7c59c;z-index:-1}.hill-two{left:28%;height:34%;bottom:-20px;background:#c4dbac}.leaf{position:absolute;width:135px;height:135px;bottom:19px;z-index:-1;opacity:.75}.leaf-left{left:14px}.leaf-right{right:0;transform:scaleX(-1)}.pet-character{position:absolute;width:min(46%,350px);right:9%;bottom:25px;z-index:0}.pet-bubble{position:absolute;right:5%;top:13%;border-radius:15px;background:#fffdfa;padding:8px 13px;font-size:12px;color:#254d3d;font-weight:600;max-width:44%}.scene-footer{margin-top:auto;position:relative;z-index:2;background:#fffdfaaf;border-top:1px solid #ffffff60;padding:12px 18px;display:flex;justify-content:space-between;align-items:center;font-size:12px;color:#254d3d}.online{display:inline-block;width:7px;height:7px;background:#4ab886;border-radius:50%;margin-right:5px}.online.offline{background:#a1aa9e}.quiet{display:flex;align-items:center;gap:6px;background:none;color:var(--primary-dark);font-weight:650;font-size:12px;border:0;cursor:pointer;white-space:nowrap;padding:6px}
.ev-card{background:var(--surface);border:1px solid var(--border);border-radius:18px;padding:18px 20px;min-width:0}.heading{display:flex;align-items:center;justify-content:space-between;gap:10px;margin-bottom:12px}.heading h3,.extra h3{font-size:15px;font-weight:700}.pill{font-size:11px;font-weight:700;background:var(--primary-light);color:var(--primary-dark);border-radius:20px;padding:4px 9px;white-space:nowrap}.tasks-card{padding:22px}.task-progress{height:6px;background:#e4e9dc;border-radius:20px;margin-bottom:8px}.task-progress i{display:block;height:100%;background:var(--primary);border-radius:inherit}.task{display:flex;align-items:center;gap:10px;padding:10px 0;border-bottom:1px solid var(--border)}.task:last-of-type{border:none}.task-icon,.action-icon,.stat-icon{display:grid;place-items:center;border-radius:12px;background:var(--primary-light);color:var(--primary-dark);width:36px;height:36px;font-size:17px;flex:none}.task-icon{border-radius:50%;width:33px;height:33px;font-size:15px}.task b{display:block;font-size:12px;font-weight:650}.task small,.hint,.quick-btn small,.stat-card small{font-size:11px;color:var(--text-muted)}.task-status{margin-left:auto;display:flex;gap:4px;align-items:center;white-space:nowrap;color:var(--text-muted);font-size:11px}.task-status.done{color:#367d62;font-weight:650}.task-status.active{color:#98601d}.details-grid{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1.2fr) minmax(0,1fr);gap:16px}.attr-row{display:grid;grid-template-columns:65px minmax(0,1fr) 30px;align-items:center;gap:8px;padding:7px 0}.attr-row span{display:flex;gap:6px;font-size:12px;align-items:center}.attr-row b{text-align:right;font-size:13px}.bar .health{background:#59a6b6}.bar .fullness{background:#e0a751}.bar .mood{background:#de8b9b}.hint{margin-top:7px}.hint.warning{color:#98601d}.quick-actions{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:8px}.quick-btn{display:flex;flex-direction:column;align-items:center;gap:4px;padding:11px 4px;border-radius:12px;border:1px solid var(--border);background:var(--bg-page);cursor:pointer;color:var(--text);font-size:12px}.quick-btn:hover{background:var(--primary-light)}.quick-btn b{font-size:12px}.quick-btn small{white-space:nowrap;font-size:10px}.plot{height:90px;display:flex;gap:8px;align-items:end}.plot>div{flex:1;display:flex;flex-direction:column;gap:4px;align-items:center;height:100%}.chartcolumn{display:flex;align-items:flex-end;height:70px;width:100%;justify-content:center}.chartcolumn i{width:60%;max-width:25px;background:#80ad9b;border-radius:5px 5px 2px 2px}.plot>div:last-child i{background:var(--primary)}.plot small{font-size:10px;color:var(--text-muted);white-space:nowrap}.stats-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:16px}.stat-card{display:flex;gap:12px;align-items:center;padding:14px 18px}.stat-card strong{display:block;font-size:23px;line-height:1.25}.extras-grid{display:grid;grid-template-columns:1.15fr 1fr 1fr;gap:16px}.extra{display:flex;align-items:center;gap:10px}.extra>.ev-icon{font-size:23px;color:var(--primary)}.extra>div{flex:1}.extra p{font-size:11px;margin-top:4px}.extra .primary{padding:8px 12px}
@media(max-width:1120px){.details-grid{grid-template-columns:1fr 1fr}.mood-card{grid-column:span 2}.extras-grid{grid-template-columns:1fr 1fr}.pet-character{right:2%;width:50%}}
@media(max-width:750px){.welcome-bar h1{font-size:28px}.welcome-bar p{font-size:11px}.welcome-bar .primary{padding:9px}.hero-grid,.details-grid{display:contents}.pet-scene{order:1}.states{order:2}.care{order:3}.tasks-card{order:4}.mood-card{order:5}.stats-grid{order:6}.extras-grid{order:7;grid-template-columns:1fr}.mood-card{grid-column:auto}.stats-grid{grid-template-columns:1fr 1fr;gap:10px}.pet-scene{min-height:280px}.pet-meta{padding:18px;max-width:58%}.pet-name-row h2{font-size:28px}.pet-bubble{top:8px;right:8px;font-size:10px}.pet-character{right:2%;width:54%;bottom:35px}.pet-meta p{font-size:11px}.sun{width:55px;height:55px;right:20%;top:30px}.ev-card{padding:14px}.task{padding:9px 0}.extra .primary{font-size:12px}.stat-card strong{font-size:20px}.quick-btn small{font-size:9px}.leaf{width:78px;height:78px}}
</style>
