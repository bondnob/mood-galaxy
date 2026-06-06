import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../api/request'

export const useMoodStore = defineStore('mood', () => {
  const galaxyData = ref(null)
  const moodList = ref([])
  const statistics = ref(null)

  async function fetchGalaxy() {
    const res = await api.get('/api/galaxy')
    galaxyData.value = res.data
    return res.data
  }

  async function fetchMoodList(page = 1, size = 20) {
    const res = await api.get('/api/mood/list', { params: { page, size } })
    moodList.value = res.data.records
    return res.data
  }

  async function createMood(data) {
    const res = await api.post('/api/mood', data)
    return res.data
  }

  async function deleteMood(id) {
    await api.delete(`/api/mood/${id}`)
  }

  async function fetchStatistics() {
    const res = await api.get('/api/statistics')
    statistics.value = res.data
    return res.data
  }

  return { galaxyData, moodList, statistics, fetchGalaxy, fetchMoodList, createMood, deleteMood, fetchStatistics }
})
