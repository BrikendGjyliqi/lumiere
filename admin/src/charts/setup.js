import {
  Chart as ChartJS,
  LineElement,
  PointElement,
  ArcElement,
  BarElement,
  CategoryScale,
  LinearScale,
  Filler,
  Tooltip,
  Legend,
} from "chart.js"

ChartJS.register(LineElement, PointElement, ArcElement, BarElement, CategoryScale, LinearScale, Filler, Tooltip, Legend)

// Match the LUMIÈRE design system rather than Chart.js's default look.
ChartJS.defaults.font.family = "Inter, ui-sans-serif, system-ui"
ChartJS.defaults.color = "rgba(255,255,255,0.55)"
