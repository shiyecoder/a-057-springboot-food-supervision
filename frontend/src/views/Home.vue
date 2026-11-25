<template>
  <!-- 消费者首页：门户风格 -->
  <div v-if="isConsumer" class="consumer-home">
    <div class="welcome-banner">
      <div class="welcome-inner">
        <div class="welcome-text">
          <h2>欢迎回来，{{ userInfo?.realName || userInfo?.username }}</h2>
          <p>查看食品信息、提交投诉建议、了解最新公告</p>
        </div>
        <div class="welcome-deco">
          <el-icon :size="80" color="rgba(255,255,255,0.12)"><Dish /></el-icon>
        </div>
      </div>
    </div>
    <div class="portal-cards">
      <div class="portal-card card-food" @click="$router.push('/food/info')">
        <div class="card-icon-wrap food-bg"><el-icon :size="28"><Dish /></el-icon></div>
        <div class="card-text">
          <h4>食品查询</h4>
          <p>查看食品详细信息、生产企业、保质期等</p>
        </div>
        <el-icon class="card-arrow" :size="16"><ArrowRight /></el-icon>
      </div>
      <div class="portal-card card-complaint" @click="$router.push('/complaint/list')">
        <div class="card-icon-wrap complaint-bg"><el-icon :size="28"><ChatDotSquare /></el-icon></div>
        <div class="card-text">
          <h4>投诉反馈</h4>
          <p>对食品安全问题提交投诉，查看处理进度</p>
        </div>
        <el-icon class="card-arrow" :size="16"><ArrowRight /></el-icon>
      </div>
      <div class="portal-card card-notice" @click="$router.push('/notice/list')">
        <div class="card-icon-wrap notice-bg"><el-icon :size="28"><Bell /></el-icon></div>
        <div class="card-text">
          <h4>公告通知</h4>
          <p>了解最新的食品安全通知和监管公告</p>
        </div>
        <el-icon class="card-arrow" :size="16"><ArrowRight /></el-icon>
      </div>
      <div class="portal-card card-profile" @click="$router.push('/profile')">
        <div class="card-icon-wrap profile-bg"><el-icon :size="28"><User /></el-icon></div>
        <div class="card-text">
          <h4>个人中心</h4>
          <p>管理个人信息、修改密码、更换头像</p>
        </div>
        <el-icon class="card-arrow" :size="16"><ArrowRight /></el-icon>
      </div>
    </div>
    <div class="notice-section">
      <div class="section-header">
        <h3>最新公告</h3>
        <el-link type="primary" @click="$router.push('/notice/list')" :underline="false" class="view-all">查看全部 →</el-link>
      </div>
      <div v-if="noticeList.length" class="notice-items">
        <div v-for="n in noticeList" :key="n.id" class="notice-row" @click="showNotice(n)">
          <div class="notice-dot"></div>
          <el-tag :type="noticeTypeColor(n.noticeType)" size="small" effect="plain" class="notice-tag">{{ n.noticeType }}</el-tag>
          <span class="notice-title">{{ n.title }}</span>
          <span class="notice-time">{{ formatDate(n.createTime) }}</span>
        </div>
      </div>
      <el-empty v-else description="暂无公告" :image-size="60" />
    </div>
    <el-dialog v-model="noticeVisible" :title="currentNotice.title" width="600px">
      <div class="notice-detail-meta">
        <el-tag size="small">{{ currentNotice.noticeType }}</el-tag>
        <span>{{ currentNotice.publisherName }}</span>
        <span>{{ formatDate(currentNotice.createTime) }}</span>
      </div>
      <div class="notice-detail-body">{{ currentNotice.content }}</div>
    </el-dialog>
  </div>

  <!-- 管理后台首页：仪表盘 -->
  <div v-else class="home-container">
    <el-row :gutter="12" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card card-1">
          <div class="stat-info"><div class="stat-value">{{ totalFood }}</div><div class="stat-label">食品总数</div></div>
          <el-icon :size="40" class="stat-icon"><Dish /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-2">
          <div class="stat-info"><div class="stat-value">{{ totalStock }}</div><div class="stat-label">库存批次</div></div>
          <el-icon :size="40" class="stat-icon"><Box /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-3">
          <div class="stat-info"><div class="stat-value">{{ warningCount }}</div><div class="stat-label">临期预警</div></div>
          <el-icon :size="40" class="stat-icon"><WarningFilled /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-4">
          <div class="stat-info"><div class="stat-value">{{ complaintCount }}</div><div class="stat-label">投诉反馈</div></div>
          <el-icon :size="40" class="stat-icon"><ChatDotSquare /></el-icon>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="12" class="chart-row">
      <el-col :span="8">
        <div class="chart-card"><div class="chart-title">食品分类统计</div><div ref="chart1" class="chart-box"></div></div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card"><div class="chart-title">临期预警统计</div><div ref="chart2" class="chart-box"></div></div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card"><div class="chart-title">监管检查结果</div><div ref="chart3" class="chart-box"></div></div>
      </el-col>
    </el-row>
    <el-row :gutter="12" class="chart-row">
      <el-col :span="8">
        <div class="chart-card"><div class="chart-title">投诉状态分布</div><div ref="chart4" class="chart-box"></div></div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card"><div class="chart-title">处理方式统计</div><div ref="chart5" class="chart-box"></div></div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card"><div class="chart-title">用户角色分布</div><div ref="chart6" class="chart-box"></div></div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ArrowRight } from '@element-plus/icons-vue'
import { getDashboardStats, getNoticeList } from '@/api'
import { formatDate } from '@/utils/date'

const userInfo = JSON.parse(localStorage.getItem('userInfo'))
const isConsumer = computed(() => userInfo?.roleKey === 'consumer')

// ====== 消费者首页数据 ======
const noticeList = ref([])
const noticeVisible = ref(false)
const currentNotice = ref({})

const showNotice = (n) => {
  currentNotice.value = n
  noticeVisible.value = true
}

const noticeTypeColor = (type) => {
  const map = { '监管通知': 'danger', '工作计划': '', '指导意见': 'success', '培训通知': 'warning', '系统通知': 'info' }
  return map[type] || ''
}

const loadConsumerData = async () => {
  try {
    const res = await getNoticeList({ pageNum: 1, pageSize: 5, status: 1 })
    noticeList.value = res.data.list || res.data.records || []
  } catch (e) { /* ignore */ }
}

// ====== 管理后台仪表盘数据 ======
const chart1 = ref(null)
const chart2 = ref(null)
const chart3 = ref(null)
const chart4 = ref(null)
const chart5 = ref(null)
const chart6 = ref(null)

const totalFood = ref(0)
const totalStock = ref(0)
const warningCount = ref(0)
const complaintCount = ref(0)

const colors = ['#1a5276', '#1e6f5c', '#28a745', '#17a2b8', '#2c3e50', '#45b7d1', '#6c757d']
const warningNameMap = { '0': '正常', '1': '临期', '2': '已过期' }
const complaintNameMap = { '0': '待处理', '1': '处理中', '2': '已处理', '3': '已驳回' }
const checkResultMap = { 'pass': '合格', 'fail': '不合格', 'rectify': '需整改' }
const handleTypeMap = { 'discount': '打折', 'remove': '下架', 'destroy': '销毁', 'donate': '捐赠' }

const initPie = (el, data, colorSet) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 11, color: '#5a6d7e' } },
    color: colorSet || colors,
    series: [{ type: 'pie', radius: ['35%', '60%'], center: ['50%', '42%'], label: { fontSize: 11 }, data }]
  })
}

const initBar = (el, xData, yData, color) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 16, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: xData, axisLabel: { fontSize: 11, color: '#5a6d7e' } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11, color: '#5a6d7e' } },
    series: [{
      type: 'bar', data: yData, barWidth: '40%',
      itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: color || '#1a5276' },
        { offset: 1, color: color ? color + '80' : '#1a527680' }
      ]), borderRadius: [4, 4, 0, 0] }
    }]
  })
}

const loadDashboard = async () => {
  try {
    const res = await getDashboardStats()
    const stats = res.data
    totalFood.value = (stats.countByCategory || []).reduce((s, i) => s + (i.value || 0), 0)
    warningCount.value = (stats.countByWarning || []).filter(i => String(i.name) !== '0').reduce((s, i) => s + (i.value || 0), 0)
    complaintCount.value = (stats.countByComplaintStatus || []).reduce((s, i) => s + (i.value || 0), 0)
    totalStock.value = (stats.countByWarning || []).reduce((s, i) => s + (i.value || 0), 0)

    await nextTick()

    initPie(chart1.value, (stats.countByCategory || []).map(i => ({ name: i.name, value: i.value })))

    const wd = (stats.countByWarning || []).map(i => ({ name: warningNameMap[String(i.name)] || String(i.name), value: i.value }))
    initBar(chart2.value, wd.map(i => i.name), wd.map(i => i.value), '#17a2b8')

    const cd = (stats.countByCheckResult || []).map(i => ({ name: checkResultMap[i.name] || i.name, value: i.value }))
    initBar(chart3.value, cd.map(i => i.name), cd.map(i => i.value), '#1e6f5c')

    initPie(chart4.value, (stats.countByComplaintStatus || []).map(i => ({ name: complaintNameMap[String(i.name)] || String(i.name), value: i.value })))

    const hd = (stats.countByHandleType || []).map(i => ({ name: handleTypeMap[i.name] || i.name, value: i.value }))
    initBar(chart5.value, hd.map(i => i.name), hd.map(i => i.value), '#28a745')

    initPie(chart6.value, (stats.countByRole || []).map(i => ({ name: i.name, value: i.value })))
  } catch (e) {
    console.error('加载仪表盘数据失败', e)
  }
}

onMounted(() => {
  if (isConsumer.value) {
    loadConsumerData()
  } else {
    loadDashboard()
  }
})
</script>

<style scoped>
/* ====== 消费者首页 ====== */
.consumer-home {
  max-width: 1200px;
  margin: 0 auto;
}
.welcome-banner {
  background: linear-gradient(135deg, #1a5276 0%, #2e7d5e 100%);
  border-radius: 12px;
  padding: 0;
  margin-bottom: 28px;
  overflow: hidden;
}
.welcome-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 36px 40px;
}
.welcome-text h2 {
  color: #fff;
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 10px 0;
  letter-spacing: 0.5px;
}
.welcome-text p {
  color: rgba(255,255,255,0.7);
  font-size: 14px;
  margin: 0;
}
.welcome-deco {
  flex-shrink: 0;
}
.portal-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 28px;
}
.portal-card {
  background: #fff;
  border-radius: 10px;
  padding: 22px 24px;
  cursor: pointer;
  transition: transform 0.22s, box-shadow 0.22s;
  box-shadow: 0 1px 6px rgba(0,0,0,0.05);
  display: flex;
  align-items: center;
  gap: 16px;
}
.portal-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.1);
}
.card-icon-wrap {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #fff;
}
.food-bg { background: linear-gradient(135deg, #2e7d5e, #3cb67a); }
.complaint-bg { background: linear-gradient(135deg, #e67e22, #f0a04b); }
.notice-bg { background: linear-gradient(135deg, #1a5276, #2c80b4); }
.profile-bg { background: linear-gradient(135deg, #6c757d, #95a5a6); }
.card-text {
  flex: 1;
  min-width: 0;
}
.card-text h4 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0 0 4px 0;
}
.card-text p {
  font-size: 13px;
  color: #909399;
  margin: 0;
  line-height: 1.4;
}
.card-arrow {
  flex-shrink: 0;
  color: #c0c4cc;
  transition: color 0.2s, transform 0.2s;
}
.portal-card:hover .card-arrow {
  color: #2e7d5e;
  transform: translateX(3px);
}
.notice-section {
  background: #fff;
  border-radius: 10px;
  padding: 22px 26px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.05);
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f2f5;
}
.section-header h3 {
  font-size: 17px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0;
}
.view-all {
  font-size: 13px;
  color: #2e7d5e !important;
}
.notice-items {
  display: flex;
  flex-direction: column;
}
.notice-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.15s;
}
.notice-row:hover {
  background: #f5f7fa;
}
.notice-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #2e7d5e;
  flex-shrink: 0;
}
.notice-tag {
  flex-shrink: 0;
}
.notice-title {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-time {
  font-size: 12px;
  color: #c0c4cc;
  flex-shrink: 0;
}
.notice-detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
}
.notice-detail-body {
  white-space: pre-wrap;
  line-height: 1.8;
  font-size: 14px;
  color: #303133;
}

/* ====== 管理后台仪表盘 ====== */
.home-container {
  height: calc(100vh - 92px);
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}
.stat-cards { flex-shrink: 0; }
.stat-card {
  padding: 16px 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.card-1 { background: linear-gradient(135deg, #1a5276, #1e6f5c); }
.card-2 { background: linear-gradient(135deg, #1e6f5c, #28a745); }
.card-3 { background: linear-gradient(135deg, #b7950b, #d4ac0d); }
.card-4 { background: linear-gradient(135deg, #17a2b8, #1a5276); }
.stat-value { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 13px; opacity: 0.85; margin-top: 4px; }
.stat-icon { opacity: 0.3; }
.chart-row { flex: 1; min-height: 0; }
.chart-card {
  background: #fff;
  border-radius: 10px;
  padding: 12px;
  height: 100%;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
}
.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #1a3c4d;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f2f5;
  flex-shrink: 0;
}
.chart-box { flex: 1; min-height: 0; }
</style>
