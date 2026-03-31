export function get(key, defaultValue = null) {
  const val = localStorage.getItem(key)
  if (!val) return defaultValue
  try {
    return JSON.parse(val)
  } catch {
    return val
  }
}

export function set(key, value) {
  if (typeof value === 'string') {
    localStorage.setItem(key, value)
  } else {
    localStorage.setItem(key, JSON.stringify(value))
  }
}

export function remove(key) {
  localStorage.removeItem(key)
}

