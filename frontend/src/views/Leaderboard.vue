<template>
  <div class="leaderboard-page">
    <el-container>
      <el-header>
        <div class="header-content">
          <el-button @click="$router.back()" style="margin-right: 20px">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1>积分排行榜</h1>
        </div>
      </el-header>

      <el-main>
        <el-card>
          <el-table :data="leaderboard" stripe>
            <el-table-column prop="rank" label="排名" width="80">
              <template #default="{ $index }">
                <el-tag
                  :type="getRankType($index + 1)"
                  size="large"
                >
                  {{ $index + 1 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="用户" width="200">
              <template #default="{ row }">
                <div class="user-cell">
                  <el-avatar :size="40">
                    {{ row.username.charAt(0).toUpperCase() }}
                  </el-avatar>
                  <span style="margin-left: 10px">{{ row.username }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="points" label="积分" sortable>
              <template #default="{ row }">
                <span class="points">{{ row.points }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="level" label="等级">
              <template #default="{ row }">
                <el-tag type="warning">Lv.{{ row.level }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/api'

interface User {
  id: number
  username: string
  points: number
  level: number
}

const leaderboard = ref<User[]>([])

const getRankType = (rank: number) => {
  if (rank === 1) return 'danger'
  if (rank === 2) return 'warning'
  if (rank === 3) return 'success'
  return 'info'
}

const loadLeaderboard = async () => {
  try {
    const response = await api.get('/points/leaderboard')
    if (response.code === 200) {
      leaderboard.value = response.data
    }
  } catch (error) {
    // 如果没有后端，先用模拟数据
    leaderboard.value = [
      { id: 1, username: 'AI大师', points: 1500, level: 16 },
      { id: 2, username: '编程达人', points: 1200, level: 13 },
      { id: 3, username: '学习标兵', points: 1000, level: 11 },
      { id: 4, username: '新手上路', points: 800, level: 9 },
      { id: 5, username: '勤奋学者', points: 600, level: 7 }
    ]
  }
}

onMounted(() => {
  loadLeaderboard()
})
</script>

<style scoped>
.leaderboard-page {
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
  max-width: 800px;
  margin: 0 auto;
}

.user-cell {
  display: flex;
  align-items: center;
}

.points {
  font-size: 18px;
  font-weight: bold;
  color: #e6a23c;
}
</style>
