export function useReveal() {
  return {
    mounted(el, binding) {
      const delay = Number(binding.arg) || 0

      const observer = new IntersectionObserver(
        (entries) => {
          entries.forEach((entry) => {
            if (entry.isIntersecting) {
              if (delay) {
                el.style.animationDelay = `${delay}ms`
              }
              el.classList.remove("opacity-0")
              el.classList.add("animate-fade-up")
              observer.unobserve(el)
            }
          })
        },
        { threshold: 0.15, rootMargin: "0px 0px -10% 0px" }
      )
      observer.observe(el)
    },
  }
}

export default useReveal
