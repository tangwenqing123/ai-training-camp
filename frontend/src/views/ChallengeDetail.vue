<template>
  <div class="challenge-detail">
    <el-container>
      <el-header>
        <div class="header-content">
          <el-button @click="$router.back()" style="margin-right: 20px">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1>挑战详情</h1>
        </div>
      </el-header>

      <el-main v-if="loading">
        <el-skeleton :rows="10" animated />
      </el-main>

      <el-main v-else-if="challenge">
        <el-card>
          <template #header>
            <div class="card-header">
              <div>
                <h2>{{ challenge.title }}</h2>
                <div class="tags">
                  <el-tag :type="getDifficultyType(challenge.difficulty)">
                    {{ getDifficultyText(challenge.difficulty) }}
                  </el-tag>
                  <el-tag type="info">{{ getCategoryText(challenge.category) }}</el-tag>
                  <el-tag type="warning">+{{ challenge.points }} 积分</el-tag>
                </div>
              </div>
            </div>
          </template>

          <div class="content" v-html="formatContent(challenge.content)"></div>

          <el-divider />

          <div class="submission" v-if="authStore.isAuthenticated">
            <h3>提交答案</h3>
            <el-input
              v-model="answer"
              type="textarea"
              :rows="10"
              placeholder="请输入你的答案..."
            />
            <div class="actions">
              <el-button
                type="primary"
                size="large"
                @click="submitAnswer"
                :loading="submitting"
                :disabled="!answer.trim()"
              >
                提交答案
              </el-button>
            </div>
          </div>

          <el-alert
            v-if="!authStore.isAuthenticated"
            title="请先登录"
            type="warning"
            description="登录后即可参与挑战"
            :closable="false"
            show-icon
            style="margin-top: 20px"
          >
            <template #default>
              <el-button type="primary" size="small" @click="$router.push('/login')">
                去登录
              </el-button>
            </template>
          </el-alert>
        </el-card>

        <!-- 提交结果 -->
        <el-dialog v-model="showResult" title="提交结果" width="50%">
          <el-result
            :icon="resultData.score >= 60 ? 'success' : 'warning'"
            :title="`得分: ${resultData.score}分`"
          >
            <template #sub-title>
              <p>{{ resultData.feedback }}</p>
            </template>
          </el-result>
          <template #footer>
            <el-button type="primary" @click="showResult = false">确定</el-button>
          </template>
        </el-dialog>
      </el-main>

      <el-main v-else>
        <el-empty description="挑战不存在" />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import api from '@/api'

const route = useRoute()
const authStore = useAuthStore()

interface Challenge {
  id: number
  title: string
  description: string
  difficulty: string
  category: string
  content: string
  points: number
}

const challenge = ref<Challenge | null>(null)
const loading = ref(true)
const answer = ref('')
const submitting = ref(false)
const showResult = ref(false)
const resultData = ref({ score: 0, feedback: '' })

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

const getCategoryText = (category: string) => {
  const map: Record<string, string> = {
    PROMPT_ENGINEERING: '提示词工程',
    STRUCTURED_OUTPUT: '结构化输出',
    AGENT: 'Agent开发',
    RAG: 'RAG知识库'
  }
  return map[category] || category
}

const formatContent = (content: string) => {
  if (!content) return ''
  return content
    .replace(/## (.*)/g, '<h2>$1</h2>')
    .replace(/### (.*)/g, '<h3>$1</h3>')
    .replace(/\n/g, '<br>')
}

const loadChallenge = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const response = await api.get(`/challenges/${id}`)
    if (response.code === 200) {
      challenge.value = response.data
    } else {
      ElMessage.error(response.message || '加载失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载挑战详情失败')
  } finally {
    loading.value = false
  }
}

const submitAnswer = async () => {
  if (!answer.value.trim()) {
    ElMessage.warning('请输入答案')
    return
  }

  if (!challenge.value) {
    ElMessage.error('挑战不存在')
    return
  }

  submitting.value = true
  try {
    const response = await api.post(`/challenges/${challenge.value.id}/submit`, {
      answer: answer.value
    })

    if (response.code === 200) {
      resultData.value = {
        score: response.data.score || 0,
        feedback: response.data.feedback || '提交成功'
      }
      showResult.value = true
      answer.value = ''
      authStore.fetchCurrentUser()
    } else {
      ElMessage.error(response.message || '提交失败')
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadChallenge()
  if (authStore.isAuthenticated) {
    authStore.fetchCurrentUser()
  }
})
</script>

<style scoped>
.challenge-detail {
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
  max-width: 900px;
  margin: 0 auto;
}

.card-header h2 {
  margin: 0 0 10px 0;
}

.tags {
  display: flex;
  gap: 8px;
}

.content {
  line-height: 1.8;
  color: #333;
}

.content :deep(h2) {
  margin-top: 20px;
  margin-bottom: 10px;
  font-size: 20px;
}

.content :deep(h3) {
  margin-top: 15px;
  margin-bottom: 8px;
  font-size: 16px;
}

.submission {
  margin-top: 20px;
}

.submission h3 {
  margin-bottom: 15px;
}

.actions {
  margin-top: 15px;
}
</style>
