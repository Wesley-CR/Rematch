/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        bg: { DEFAULT: '#0a0a0f', card: '#12121a', elevated: '#1a1a26' },
        border: { DEFAULT: '#2a2a3d' },
        accent: { DEFAULT: '#00d4d4', hover: '#00b8b8', soft: 'rgba(0,212,212,0.1)' },
        text: { DEFAULT: '#e8e8f0', muted: '#8888aa', faint: '#555570' },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
}
