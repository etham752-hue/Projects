import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export type ThemeMode = 'light' | 'dark'

export const useThemeStore = defineStore('theme', () => {
  const isDark = ref(true)

  const themeMode = ref<ThemeMode>('dark')

  function toggleTheme() {
    isDark.value = !isDark.value
    themeMode.value = isDark.value ? 'dark' : 'light'
    localStorage.setItem('theme', themeMode.value)
    updateDOMTheme()
  }

  function setTheme(mode: ThemeMode) {
    themeMode.value = mode
    isDark.value = mode === 'dark'
    localStorage.setItem('theme', mode)
    updateDOMTheme()
  }

  function updateDOMTheme() {
    document.documentElement.className = themeMode.value
  }

  function loadTheme() {
    const savedTheme = localStorage.getItem('theme') as ThemeMode | null
    if (savedTheme) {
      setTheme(savedTheme)
    } else {
      const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
      setTheme(prefersDark ? 'dark' : 'light')
    }
  }

  watch(isDark, () => {
    updateDOMTheme()
  })

  return {
    isDark,
    themeMode,
    toggleTheme,
    setTheme,
    loadTheme
  }
})