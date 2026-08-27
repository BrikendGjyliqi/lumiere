// tailwind.config.cjs
module.exports = {
  content: ["./index.html", "./src/**/*.{vue,js,ts,jsx,tsx}"],
  theme: {
    extend: {
      colors: {
        ink: {
          950: "#0a0d14",
          900: "#0f1320",
          800: "#161b2c",
          700: "#1e2439",
        },
        gold: {
          50: "#fbf3e3",
          100: "#f6e6c2",
          200: "#efd196",
          300: "#e8c98a",
          400: "#dbb56b",
          500: "#c99a4d",
          600: "#a67d3b",
        },
        teal: {
          100: "#dff1f4",
          200: "#bde3e9",
          300: "#9dd4de",
          400: "#7cc4d4",
          500: "#5fb0c1",
          600: "#488c9b",
        },
        glass: {
          light: "rgba(255,255,255,0.08)",
          DEFAULT: "rgba(255,255,255,0.06)",
          dark: "rgba(255,255,255,0.04)",
          border: "rgba(255,255,255,0.12)",
        },
      },
      fontFamily: {
        display: ['"Bricolage Grotesque"', "ui-sans-serif", "system-ui"],
        sans: ["Inter", "ui-sans-serif", "system-ui"],
      },
      boxShadow: {
        glow: "0 0 60px -10px rgba(232,201,138,0.35)",
        "glow-lg": "0 0 90px -10px rgba(232,201,138,0.45)",
        "glow-teal": "0 0 60px -10px rgba(157,212,222,0.35)",
        glass: "0 8px 32px 0 rgba(0,0,0,0.35), inset 0 1px 0 0 rgba(255,255,255,0.08)",
      },
      backdropBlur: {
        xs: "2px",
      },
      animation: {
        float: "float 6s ease-in-out infinite",
        blob: "blob 18s ease-in-out infinite",
        shine: "shine 1.2s ease-out",
        "fade-up": "fadeUp 0.6s ease-out both",
        "fade-in": "fadeIn 0.5s ease-out both",
        shimmer: "shimmer 1.6s ease-in-out infinite",
      },
      keyframes: {
        float: {
          "0%, 100%": { transform: "translateY(0)" },
          "50%": { transform: "translateY(-18px)" },
        },
        shimmer: {
          "0%": { backgroundPosition: "-200% 0" },
          "100%": { backgroundPosition: "200% 0" },
        },
        blob: {
          "0%, 100%": { transform: "translate(0, 0) scale(1)" },
          "33%": { transform: "translate(4%, 6%) scale(1.08)" },
          "66%": { transform: "translate(-3%, -4%) scale(0.95)" },
        },
        shine: {
          "0%": { backgroundPosition: "-200% 0" },
          "100%": { backgroundPosition: "200% 0" },
        },
        fadeUp: {
          "0%": { opacity: "0", transform: "translateY(24px)" },
          "100%": { opacity: "1", transform: "translateY(0)" },
        },
        fadeIn: {
          "0%": { opacity: "0" },
          "100%": { opacity: "1" },
        },
      },
    },
  },
  plugins: [],
};
