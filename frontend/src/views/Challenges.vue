<template>
  <div class="challenges-page">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>AI程序员技术练兵场</h1>
          <div class="header-actions">
            <el-button v-if="!authStore.isAuthenticated" type="primary" @click="$router.push('/login')">
              登录
            </el-button>
            <template v-else>
              <el-tag type="warning" style="margin-right: 10px">
                积分: {{ authStore.user?.points }} | 等级: {{ authStore.user?.level }}
              </el-tag>
              <el-button @click="$router.push('/profile')">个人中心</el-button>
              <el-button @click="$router.push('/leaderboard')">排行榜</el-button>
              <el-button type="danger" @click="handleLogout">退出</el-button>
            </template>
          </div>
        </div>
      </el-header>

      <el-main>
        <el-row :gutter="20" style="margin-bottom: 20px">
          <el-col :span="6">
            <el-select v-model="filters.difficulty" placeholder="难度筛选" clearable @change="loadChallenges">
              <el-option label="入门" value="BEGINNER" />
              <el-option label="初级" value="INTERMEDIATE" />
              <el-option label="中级" value="ADVANCED" />
              <el-option label="高级" value="EXPERT" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select v-model="filters.category" placeholder="分类筛选" clearable @change="loadChallenges">
              <el-option label="提示词工程" value="PROMPT_ENGINEERING" />
              <el-option label="结构化输出" value="STRUCTURED_OUTPUT" />
              <el-option label="Agent开发" value="AGENT" />
              <el-option label="RAG知识库" value="RAG" />
            </el-select>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col
            v-for="challenge in challenges"
            :key="challenge.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
          >
            <el-card class="challenge-card" shadow="hover" @click="goToChallenge(challenge.id)">
              <div class="challenge-header">
                <el-tag :type="getDifficultyType(challenge.difficulty)" size="small">
                  {{ getDifficultyText(challenge.difficulty) }}
                </el-tag>
                <el-tag type="info" size="small">{{ challenge.category }}</el-tag>
              </div>
              <h3>{{ challenge.title }}</h3>
              <p class="description">{{ challenge.description }}</p>
              <div class="challenge-footer">
                <span class="points">+{{ challenge.points }} 积分</span>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadChallenges"
          @current-change="loadChallenges"
          style="margin-top: 20px; justify-content: center"
        />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import api from '@/api'

interface Challenge {
  id: number
  title: string
  description: string
  difficulty: string
  category: string
  points: number
}

const router = useRouter()
const authStore = useAuthStore()

const challenges = ref<Challenge[]>([])
const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

const filters = reactive({
  difficulty: '',
  category: ''
})

const loadChallenges = async () => {
  try {
    const params: any = {
      page: pagination.page - 1,
      size: pagination.size
    }
    if (filters.difficulty) params.difficulty = filters.difficulty
    if (filters.category) params.category = filters.category

    const response = await api.get('/challenges', { params })
    if (response.code === 200) {
      challenges.value = response.data.content
      pagination.total = response.data.totalElements
    }
  } catch (error) {
    ElMessage.error('加载挑战列表失败')
  }
}

const getDifficultyType = (difficulty: string) => {
  const map: Record<string, any> = {
    BEGINNER: 'success',
    INTERMEDIATE: 'warning',
    ADVANCED: 'danger',
    EXPERT: ''
  }
  return map[difficulty] || 'info'
}

const getDifficultyText = (difficulty: string) => {
  const map: Record<string, string> = {
    BEGINNER: '入门',
    INTERMEDIATE: '初级',
    ADVANCED: '中级',
    EXPERT: '高级'
  }
  return map[difficulty] || difficulty
}

const goToChallenge = (id: number) => {
  router.push(`/challenges/${id}`)
}

const handleLogout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
}

onMounted(() => {
  loadChallenges()
  if (authStore.isAuthenticated) {
    authStore.fetchCurrentUser()
  }
})
</script>

<style scoped>
.challenges-page {
  min-height: 100vh;
}

.el-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
  color: #409eff;
}

.header-actions {
  display: flex;
  align-items: center;
}

.el-main {
  max-width: 1400px;
  margin: 0 auto;
}

.challenge-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.2s;
}

.challenge-card:hover {
  transform: translateY(-5px);
}

.challenge-header {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.challenge-card h3 {
  margin: 10px 0;
  font-size: 18px;
  color: #333;
}

.description {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  height: 42px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.challenge-footer {
  margin-top: 15px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}

.points {
  color: #e6a23c;
  font-weight: bold;
}
</style>
