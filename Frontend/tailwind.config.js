/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        // Brand palette (all six colors from the reference)
        navy: '#29334F',    // Deep Navy   — sidebar, primary text
        blue: '#354D7A',    // Dark Blue   — primary accent / active states
        azure: '#4569A5',   // Medium Blue — links, secondary accent
        sky: '#8FAFC9',     // Soft Blue   — faint labels, muted icons
        aqua: '#C4E2E2',    // Pale Aqua   — subtle highlight fills, borders
        cream: '#F8F7F2',   // Warm White  — page background

        // Functional roles mapped onto the palette
        base: '#F8F7F2',
        panel: '#FFFFFF',
        raised: '#EFF4F4',
        line: '#DCE6E9',
        ink: '#29334F',
        muted: '#4A5A78',
        faint: '#8FAFC9',
        teal: '#4569A5',    // "healthy / active" reuses Medium Blue
        violet: '#354D7A',  // identifiers reuse Dark Blue
        amber: '#B9873F',   // status-only: pending / low stock
        red: '#B75A50',     // status-only: failed / out of stock
      },
      fontFamily: {
        mono: ['"JetBrains Mono"', 'ui-monospace', 'SFMono-Regular', 'monospace'],
        sans: ['"Avenir Next"', 'Avenir', 'Inter', 'ui-sans-serif', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        glow: '0 0 0 1px rgba(69,105,165,0.18), 0 0 20px rgba(69,105,165,0.10)',
      },
    },
  },
  plugins: [],
}
