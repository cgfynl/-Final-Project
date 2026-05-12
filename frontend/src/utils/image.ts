export const fallbackImage =
  'data:image/svg+xml;charset=UTF-8,' +
  encodeURIComponent(`
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 800 600">
      <defs>
        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#e7f1fb"/>
          <stop offset="1" stop-color="#f8fbff"/>
        </linearGradient>
      </defs>
      <rect width="800" height="600" fill="url(#bg)"/>
      <rect x="220" y="160" width="360" height="250" rx="28" fill="#ffffff" stroke="#9bc4ee" stroke-width="12"/>
      <circle cx="330" cy="285" r="46" fill="#2d8fe8"/>
      <path d="M410 255h92v60h-92z" fill="#ffb84d"/>
      <path d="M255 450h290" stroke="#2b425c" stroke-width="18" stroke-linecap="round"/>
      <text x="400" y="525" text-anchor="middle" font-family="Arial, sans-serif" font-size="42" font-weight="700" fill="#2b425c">商品图片</text>
    </svg>
  `)

export function onImageError(event: Event) {
  const image = event.target as HTMLImageElement
  if (image.src !== fallbackImage) {
    image.src = fallbackImage
  }
}
