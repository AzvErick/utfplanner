/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        accent: {
          DEFAULT: '#F5B800',
          dim: '#F5B80020',
        },
        page: '#EAF0F8',
        card: '#FFFFFF',
        dark: {
          DEFAULT: '#1A1D2C',
          800: '#141625',
          700: '#1A1D2C',
          600: '#222438',
          500: '#2A2D3E',
          900: '#0F1120',
        },
        danger: '#FF4757',
        success: '#2ED573',
        info: '#5B9BFF',
      },
      fontFamily: {
        mono: ['"Space Mono"', 'monospace'],
        sans: ['"DM Sans"', 'system-ui', 'sans-serif'],
      },
      animation: {
        'fade-in': 'fadeIn 0.4s ease both',
        'slide-up': 'slideUp 0.4s ease both',
      },
      keyframes: {
        fadeIn: {
          from: { opacity: '0' },
          to: { opacity: '1' },
        },
        slideUp: {
          from: { opacity: '0', transform: 'translateY(16px)' },
          to: { opacity: '1', transform: 'translateY(0)' },
        },
      },
    },
  },
  plugins: [],
}
