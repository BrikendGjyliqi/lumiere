import { watchEffect } from "vue"

function ensureDescriptionTag() {
  let tag = document.querySelector('meta[name="description"]')
  if (!tag) {
    tag = document.createElement("meta")
    tag.setAttribute("name", "description")
    document.head.appendChild(tag)
  }
  return tag
}

export function useMeta(source) {
  watchEffect(() => {
    const { title, description } = typeof source === "function" ? source() : source

    if (title) document.title = title
    if (description) ensureDescriptionTag().setAttribute("content", description)
  })
}

export default useMeta
