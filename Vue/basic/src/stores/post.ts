/**
 * 帖子 Store — 管理帖子的增删改查
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Post, Comment } from '@/types/post'
import { toPost } from '@/types/post'
import * as postApi from '@/api/posts'

export const usePostStore = defineStore('posts', () => {
  const posts = ref<Post[]>([])
  const isLoading = ref(false)
  const likedPostIds = ref<Set<string>>(new Set())

  const postsById = computed(() => {
    const map = new Map<string, Post>()
    posts.value.forEach(post => map.set(post.id, post))
    return map
  })

  /**
   * 发布新帖子
   */
  async function addPost(
    content: string,
    images?: File[],
    replyTo?: string
  ): Promise<Post | null> {
    try {
      const p = await postApi.createPost(content, images, replyTo)
      const post = toPost(p)
      posts.value.unshift(post)
      return post
    } catch (err) {
      console.error('发布失败:', err)
      return null
    }
  }

  /**
   * 点赞/取消点赞
   */
  async function toggleLike(postId: string) {
    const post = postsById.value.get(postId)
    if (!post) return
    try {
      await postApi.toggleLike(postId)
      // 乐观更新
      post.isLiked = !post.isLiked
      post.likes += post.isLiked ? 1 : -1
      if (post.isLiked) {
        likedPostIds.value.add(postId)
      } else {
        likedPostIds.value.delete(postId)
      }
    } catch (err) {
      console.error('点赞失败:', err)
    }
  }

  /**
   * 转发帖子
   */
  async function repost(postId: string) {
    try {
      const p = await postApi.repostPost(postId)
      const newPost = toPost(p)
      posts.value.unshift(newPost)

      // 更新原帖转发计数
      const original = postsById.value.get(postId)
      if (original) {
        original.repostCount++
        original.isReposted = true
      }
    } catch (err) {
      console.error('转发失败:', err)
    }
  }

  /**
   * 添加评论
   */
  async function addComment(postId: string, content: string): Promise<boolean> {
    try {
      await postApi.addComment(postId, content)
      const post = postsById.value.get(postId)
      if (post) {
        post.comments.push({
          id: Date.now().toString(),
          postId,
          userId: '',
          username: '',
          avatar: '',
          content,
          createdAt: new Date(),
          likes: 0,
          isLiked: false
        })
      }
      return true
    } catch (err) {
      console.error('评论失败:', err)
      return false
    }
  }

  /**
   * 获取推荐 Feed
   */
  async function fetchForYouFeed(): Promise<Post[]> {
    isLoading.value = true
    try {
      const data = await postApi.getForYouFeed()
      const list = data.map(toPost)
      posts.value = mergePosts(posts.value, list)
      return list
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取关注 Feed
   */
  async function fetchFollowingFeed(): Promise<Post[]> {
    isLoading.value = true
    try {
      const data = await postApi.getFollowingFeed()
      const list = data.map(toPost)
      posts.value = mergePosts(posts.value, list)
      return list
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取帖子详情（含回复链）
   */
  async function fetchPostDetail(postId: string) {
    try {
      return await postApi.getPostDetail(postId)
    } catch (err) {
      console.error('获取帖子详情失败:', err)
      return null
    }
  }

  /**
   * 获取用户帖子
   */
  async function fetchUserPosts(userId: string): Promise<Post[]> {
    try {
      const data = await postApi.getUserPosts(userId)
      return data.map(toPost)
    } catch (err) {
      console.error('获取用户帖子失败:', err)
      return []
    }
  }

  /**
   * 搜索帖子
   */
  async function searchPosts(query: string): Promise<Post[]> {
    try {
      const data = await postApi.searchPosts(query)
      return data.map(toPost)
    } catch (err) {
      console.error('搜索失败:', err)
      return []
    }
  }

  /**
   * 合并帖子列表（去重）
   */
  function mergePosts(existing: Post[], incoming: Post[]): Post[] {
    const existingIds = new Set(existing.map(p => p.id))
    const newPosts = incoming.filter(p => !existingIds.has(p.id))
    return [...existing, ...newPosts]
  }

  return {
    posts,
    isLoading,
    likedPostIds,
    postsById,
    addPost,
    toggleLike,
    repost,
    addComment,
    fetchForYouFeed,
    fetchFollowingFeed,
    fetchPostDetail,
    fetchUserPosts,
    searchPosts
  }
})
