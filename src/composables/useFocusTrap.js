const FOCUSABLE_SELECTOR =
  'a[href], button:not([disabled]), textarea:not([disabled]), input:not([disabled]), select:not([disabled]), [tabindex]:not([tabindex="-1"])'

export function useFocusTrap(containerRef, options = {}) {
  const { onEscape } = options
  let previousActiveElement = null

  function getFocusable() {
    if (!containerRef.value) return []
    return Array.from(containerRef.value.querySelectorAll(FOCUSABLE_SELECTOR)).filter(
      (el) => el.offsetParent !== null
    )
  }

  function onKeydown(e) {
    if (e.key === "Escape" && onEscape) {
      onEscape()
      return
    }
    if (e.key !== "Tab") return

    const focusable = getFocusable()
    if (focusable.length === 0) return
    const first = focusable[0]
    const last = focusable[focusable.length - 1]

    if (e.shiftKey && document.activeElement === first) {
      e.preventDefault()
      last.focus()
    } else if (!e.shiftKey && document.activeElement === last) {
      e.preventDefault()
      first.focus()
    }
  }

  function activate() {
    previousActiveElement = document.activeElement
    document.addEventListener("keydown", onKeydown)
    requestAnimationFrame(() => {
      const focusable = getFocusable()
      if (focusable.length) focusable[0].focus()
      else containerRef.value?.focus()
    })
  }

  function deactivate() {
    document.removeEventListener("keydown", onKeydown)
    if (previousActiveElement?.focus) previousActiveElement.focus()
    previousActiveElement = null
  }

  return { activate, deactivate }
}

export default useFocusTrap
