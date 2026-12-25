# PriceScout Companion Website

Responsive web version of **PriceScout** built with zero build dependencies so you can open it immediately or deploy it anywhere in seconds.

## Features
- Live multi-platform price check launcher (Amazon, Best Buy, Walmart, Target, eBay, Newegg, Google Shopping) with configurable affiliate tracking tags
- Custom side-by-side landed cost calculator (`price + shipping`)
- Reference deal catalog with category filtering, sorting, and 90-day SVG price-history modal
- Browser-saved Watchlist & Target Alerts (`localStorage`)
- Monetization & Revenue Hub: outbound click analytics, editable affiliate IDs, clearly labeled Sponsored placements, AdSense slot placeholder, and PriceScout Pro waitlist

## Deploy
- **Firebase Hosting**: point `hosting.public` in `firebase.json` to `website` and run `firebase deploy --only hosting`.
- **Vercel / Netlify**: drag-and-drop the `/website` folder or deploy with no build command.
