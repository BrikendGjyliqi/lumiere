<template>
  <section id="contact" class="relative py-24 px-6">
    <div class="max-w-6xl mx-auto glass-panel p-10 md:p-14 rounded-[2rem]">
      <p class="text-gold-300 text-xs tracking-widest uppercase mb-4">Get In Touch</p>

      <h2 v-reveal class="opacity-0 section-title text-white mb-4">
        We're here to help you <span class="text-gradient-gold">see better</span>.
      </h2>

      <p v-reveal class="opacity-0 text-white/70 max-w-xl">
        Book an eye examination, ask about a frame, or just say hello — our team replies
        within one business day.
      </p>

      <div class="grid md:grid-cols-2 gap-12 mt-10">
        <!-- LEFT: INFO -->
        <div>
          <div class="space-y-6">
            <div class="flex items-center gap-4">
              <div class="w-12 h-12 shrink-0 rounded-full glass-panel flex items-center justify-center text-gold-300">
                <i class="fas fa-phone" aria-hidden="true"></i>
              </div>
              <div>
                <p class="text-xs uppercase tracking-wide text-white/50">Phone</p>
                <p class="text-white font-medium">+383 49 123 456</p>
              </div>
            </div>

            <div class="flex items-center gap-4">
              <div class="w-12 h-12 shrink-0 rounded-full glass-panel flex items-center justify-center text-gold-300">
                <i class="fas fa-envelope" aria-hidden="true"></i>
              </div>
              <div>
                <p class="text-xs uppercase tracking-wide text-white/50">Email</p>
                <p class="text-white font-medium">support@glassesstore.com</p>
              </div>
            </div>

            <div class="flex items-center gap-4">
              <div class="w-12 h-12 shrink-0 rounded-full glass-panel flex items-center justify-center text-gold-300">
                <i class="fas fa-map-marker-alt" aria-hidden="true"></i>
              </div>
              <div>
                <p class="text-xs uppercase tracking-wide text-white/50">Location</p>
                <p class="text-white font-medium">Prishtinë, Kosovë</p>
              </div>
            </div>
          </div>

          <button type="button" class="btn-primary mt-8 w-full md:w-auto" @click="goBook">
            Book Eye Examination
          </button>

          <div class="glass-panel px-4 py-3 mt-6 text-sm text-white/60 w-fit">
            Mon–Sat 9:00–19:00 · Sun closed
          </div>
        </div>

        <!-- RIGHT: FORM -->
        <form novalidate class="space-y-4" @submit.prevent="submitContact">
          <div>
            <input v-model="form.name" type="text" placeholder="Your Name" aria-label="Your Name" class="input-glass" />
            <p v-if="errors.name" class="text-red-300 text-xs mt-1">{{ errors.name }}</p>
          </div>

          <div>
            <input v-model="form.email" type="email" placeholder="Your Email" aria-label="Your Email" class="input-glass" />
            <p v-if="errors.email" class="text-red-300 text-xs mt-1">{{ errors.email }}</p>
          </div>

          <div>
            <textarea
              v-model="form.message"
              rows="5"
              placeholder="Your Message"
              aria-label="Your Message"
              class="input-glass resize-none"
            ></textarea>
            <p v-if="errors.message" class="text-red-300 text-xs mt-1">{{ errors.message }}</p>
          </div>

          <button type="submit" class="btn-primary w-full">Send Message</button>
        </form>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive } from "vue"
import { useRouter } from "vue-router"

const router = useRouter()

const form = reactive({ name: "", email: "", message: "" })
const errors = reactive({ name: "", email: "", message: "" })

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function goBook() {
  router.push({ path: "/profile", query: { open: "appointments" } })
}

function validate() {
  errors.name = form.name.trim() ? "" : "Please enter your name."
  errors.email = emailPattern.test(form.email.trim()) ? "" : "Please enter a valid email."
  errors.message = form.message.trim() ? "" : "Please write a short message."
  return !errors.name && !errors.email && !errors.message
}

function submitContact() {
  if (!validate()) return
  alert("Thanks — we'll get back to you soon.")
  form.name = ""
  form.email = ""
  form.message = ""
}
</script>
