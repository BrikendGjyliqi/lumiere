export const COLORS = {
  gold: "#e8c98a",
  goldSoft: "rgba(232,201,138,0.15)",
  teal: "#9dd4de",
  tealSoft: "rgba(157,212,222,0.15)",
  white70: "rgba(255,255,255,0.7)",
  white40: "rgba(255,255,255,0.4)",
  grid: "rgba(255,255,255,0.08)",
}

// A varied but on-brand palette for multi-slice charts (category/payment-method donuts),
// gold and teal first since those are the two accent colors everywhere else in the admin.
export const PALETTE = ["#e8c98a", "#9dd4de", "#dbb56b", "#5fb0c1", "#f6e6c2", "#488c9b", "#c99a4d", "#bde3e9"]

const TOOLTIP_STYLE = {
  backgroundColor: "#161b2c",
  titleColor: "#ffffff",
  bodyColor: "rgba(255,255,255,0.8)",
  borderColor: "rgba(255,255,255,0.12)",
  borderWidth: 1,
  padding: 10,
  cornerRadius: 10,
  titleFont: { family: "Inter", weight: "600", size: 12 },
  bodyFont: { family: "Inter", size: 12 },
}

export function axisChartOptions(overrides = {}) {
  return {
    responsive: true,
    maintainAspectRatio: false,
    interaction: { mode: "index", intersect: false },
    plugins: {
      legend: { display: false },
      tooltip: TOOLTIP_STYLE,
    },
    scales: {
      x: {
        ticks: { color: COLORS.white40, font: { family: "Inter", size: 11 } },
        grid: { color: "transparent" },
        border: { color: COLORS.grid },
      },
      y: {
        ticks: { color: COLORS.white40, font: { family: "Inter", size: 11 } },
        grid: { color: COLORS.grid },
        border: { display: false },
        beginAtZero: true,
      },
    },
    ...overrides,
  }
}

export function donutChartOptions(overrides = {}) {
  return {
    responsive: true,
    maintainAspectRatio: false,
    cutout: "68%",
    plugins: {
      legend: {
        position: "bottom",
        labels: {
          color: COLORS.white70,
          font: { family: "Inter", size: 11 },
          padding: 14,
          usePointStyle: true,
          pointStyle: "circle",
        },
      },
      tooltip: TOOLTIP_STYLE,
    },
    ...overrides,
  }
}

export function goldAreaGradient(ctx, height = 260) {
  const gradient = ctx.createLinearGradient(0, 0, 0, height)
  gradient.addColorStop(0, "rgba(232,201,138,0.35)")
  gradient.addColorStop(1, "rgba(232,201,138,0)")
  return gradient
}
