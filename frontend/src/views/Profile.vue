<template>
  <div class="profile-page">
    <el-container>
      <el-header>
        <div class="header-content">
          <el-button @click="$router.back()" style="margin-right: 20px">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1>个人中心</h1>
        </div>
      </el-header>

      <el-main v-if="authStore.user">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card>
              <div class="user-info">
                <el-avatar :size="100" style="font-size: 40px">
                  {{ authStore.user.username.charAt(0).toUpperCase() }}
                </el-avatar>
                <h2>{{ authStore.user.username }}</h2>
                <p>{{ authStore.user.email }}</p>
              </div>

              <el-divider />

              <div class="stats">
                <div class="stat-item">
                  <span class="label">积分</span>
                  <span class="value">{{ authStore.user.points }}</span>
                </div>
                <div class="stat-item">
                  <span class="label">等级</span>
                  <span class="value">Lv.{{ authStore.user.level }}</span>
                </div>
              </div>

              <el-button type="danger" style="width: 100%; margin-top: 20px" @click="handleLogout">
                退出登录
              </el-button>
            </el-card>
          </el-col>

          <el-col :span="16">
            <el-card>
              <template #header>
                <h3>我的挑战进度</h3>
              </template>

              <el-table :data="progressList" stripe>
                <el-table-column prop="challenge.title" label="挑战名称" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="score" label="得分" width="80">
                  <template #default="{ row }">
                    {{ row.score || '-' }}
                  </template>
                </el-table-column>
                <el-table-column prop="completedAt" label="完成时间" width="180">
                  <template #default="{ row }">
                    {{ row.completedAt ? formatDate(row.completedAt) : '-' }}
                  </template>
                </el-table-column>
              </el-table>
            </el-card>

            <el-card style="margin-top: 20px">
              <template #header>
                <h3>我的成就</h3>
              </template>

              <el-empty v-if="achievements.length === 0" description="暂无成就" />

              <el-row :gutter="10" v-else>
                <el-col v-for="achievement in achievements" :key="achievement.id" :span="8">
                  <el-card shadow="hover" class="achievement-card">
                    <el-icon size="40" color="#FFD700">
                      <Trophy />
                    </el-icon>
                    <h4>{{ achievement.name }}</h4>
                    <p>{{ achievement.description }}</p>
                  </el-card>
                </el-col>
              </el-row>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import api from '@/api'

const router = useRouter()
const authStore = useAuthStore()

const progressList = ref<any[]>([])
const achievements = ref<any[]>([])

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    NOT_STARTED: 'info',
    IN_PROGRESS: 'warning',
    COMPLETED: 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    NOT_STARTED: '未开始',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成'
  }
  return map[status] || status
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}

const loadProgress = async () => {
  try {
    const response = await api.get('/challenges/my-progress')
    if (response.code === 200) {
      progressList.value = response.data
    }
  } catch (error) {
    console.error('加载进度失败', error)
  }
}

const handleLogout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  authStore.fetchCurrentUser()
  loadProgress()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
}

.el-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.header-content h1 {
  margin: 0;
  font-size: 20px;
}

.el-main {
  max-width: 1200px;
  margin: 0 auto;
}

.user-info {
  text-align: center;
  padding: 20px 0;
}

.user-info h2 {
  margin: 15px 0 5px;
}

.user-info p {
  color: #666;
  margin: 0;
}

.stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.stat-item {
  text-align: center;
}

.stat-item .label {
  display: block;
  color: #999;
  font-size: 14px;
}

.stat-item .value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-top: 5px;
}

.achievement-card {
  text-align: center;
  margin-bottom: 10px;
}

.achievement-card h4 {
  margin: 10px 0 5px;
}

.achievement-card p {
  margin: 0;
  font-size: 12px;
  color: #666;
}
</style>
