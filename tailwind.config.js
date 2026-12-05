/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/main/webapp/**/*.xhtml",
    "./src/main/webapp/**/*.js",
  ],
  theme: {
    extend: {
      colors: {
        // Editorial Efficiency Design System
        primary: {
          DEFAULT: '#00478d',
          container: '#005eb8',
        },
        surface: {
          DEFAULT: '#f7f9fb',
          'container-low': '#f2f4f6',
          'container-lowest': '#ffffff',
          'container-high': '#eaecee',
          'container-highest': '#e0e3e5',
        },
        on: {
          surface: '#191c1e',
          'surface-variant': '#515f74',
          primary: '#ffffff',
        },
        error: {
          DEFAULT: '#ba1a1a',
          container: '#ffdad6',
        },
        tertiary: {
          DEFAULT: '#00514a',
          container: '#a7f3e8',
        },
        secondary: {
          DEFAULT: '#515f74',
          container: '#e0e3e5',
        },
      },
      fontFamily: {
        display: ['Manrope', 'sans-serif'],
        body: ['Inter', 'sans-serif'],
      },
      fontSize: {
        'display-md': ['45px', { lineHeight: '52px', fontWeight: '700' }],
        'headline-sm': ['24px', { lineHeight: '32px', fontWeight: '700' }],
        'body-md': ['14px', { lineHeight: '20px', fontWeight: '400' }],
        'label-md': ['12px', { lineHeight: '16px', fontWeight: '500' }],
      },
      borderRadius: {
        'sm': '0.125rem',
        'md': '0.375rem',
        'lg': '0.5rem',
        'full': '9999px',
      },
      boxShadow: {
        'ambient': '0px 12px 32px rgba(25, 28, 30, 0.06)',
        'glass': '0px 4px 16px rgba(25, 28, 30, 0.08)',
        'ghost': '0px 0px 0px 2px rgba(0, 71, 141, 0.2)',
      },
      spacing: {
        'space-3': '0.75rem',
        'space-4': '1rem',
      },
      backgroundImage: {
        'primary-gradient': 'linear-gradient(to right, #00478d, #005eb8)',
      },
    },
  },
  plugins: [],
}