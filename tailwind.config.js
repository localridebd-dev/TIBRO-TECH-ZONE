/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        forest: {
          void: '#030B06',
          deep: '#04120B',
          surface: '#081F13',
          elevated: '#0D2B1B',
          border: '#17472C',
          muted: '#143824',
        },
        neon: {
          green: '#22FF66',
          dim: '#00C853',
        },
        sage: {
          soft: '#E6F4EC',
          muted: '#9AB8A6',
          dim: '#6B8A78',
        },
      },
      fontFamily: {
        display: ['"Space Grotesk"', 'system-ui', 'sans-serif'],
        sans: ['"Plus Jakarta Sans"', 'system-ui', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'monospace'],
      },
      boxShadow: {
        neon: '0 0 24px rgba(34, 255, 102, 0.18)',
        card: '0 12px 32px rgba(0, 0, 0, 0.38)',
      },
    },
  },
  plugins: [],
};
