/**
 * Feed Store — 管理信息流状态（Following / For You）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Post } from '@/types/post'
import { usePostStore } from './post'

export const useFeedStore = defineStore('feed', () => {
  const activeFeed = ref<'following' | 'for-you'>('for-you')
  const followingPosts = ref<Post[]>([])
  const forYouPosts = ref<Post[]>([])
  const isLoading = ref(false)

  const postStore = usePostStore()

  /** 切换 Feed 类型并加载数据 */
  async function setActiveFeed(type: 'following' | 'for-you') {
    activeFeed.value = type
    isLoading.value = true
    try {
      if (type === 'following') {
        followingPosts.value = await postStore.fetchFollowingFeed()
      } else {
        forYouPosts.value = await postStore.fetchForYouFeed()
      }
    } finally {
      isLoading.value = false
    }
  }

  /** 刷新当前 Feed */
  async function refreshFeed() {
    await setActiveFeed(activeFeed.value)
  }

  /** 初始化 Feed */
  async function initFeed() {
    await setActiveFeed('for-you')
  }

  return {
    activeFeed,
    followingPosts,
    forYouPosts,
    isLoading,
    setActiveFeed,
    refreshFeed,
    initFeed
  }
})
