# Buyzz

![Build](https://github.com/Caspianromeo29/buyzz/actions/workflows/build.yml/badge.svg)

A shopping simulator for Android. Browse, add to cart and place orders with no real payment. All the feel of shopping, none of the spending.

## Screenshots
<table>
<tr><td><img src="screenshots/1.png" width="200" alt="Buyzz screenshot 1"></td><td><img src="screenshots/2.png" width="200" alt="Buyzz screenshot 2"></td><td><img src="screenshots/3.png" width="200" alt="Buyzz screenshot 3"></td><td><img src="screenshots/4.png" width="200" alt="Buyzz screenshot 4"></td></tr>
<tr><td><img src="screenshots/5.png" width="200" alt="Buyzz screenshot 5"></td><td><img src="screenshots/6.png" width="200" alt="Buyzz screenshot 6"></td><td><img src="screenshots/7.png" width="200" alt="Buyzz screenshot 7"></td><td><img src="screenshots/8.png" width="200" alt="Buyzz screenshot 8"></td></tr>
</table>

## Features
- Nine categories: Groceries, Fashion, Electronics, Home & Decor, Beauty, Bikes, Cars, Furniture, Toys & Kids
- Search, product pages with image gallery and specs, wishlist
- Cart, coupons and a full checkout with no real payment
- Order history and invoices
- Sticker album rewards
- Saved addresses with location lookup
- Google Sign-In, with your data saved to your own Google Drive
- Help form with screenshot attachment

## Built with
- Kotlin and Jetpack Compose
- Google Sign-In, Firebase Authentication and Google Drive

## Setup
1. Create your own Firebase project and put `google-services.json` in the `app` folder.
2. Set your own web client ID (`default_web_client_id`) in `app/src/main/res/values/strings.xml`.
3. Add `SERVER_HOST=your.server.address` to `local.properties`.
4. Your server provides the catalog on port 8081 and the help form on port 8083. Server files and the full catalog are not included in this repository. See the [server guide](docs/CATALOG.md) for the file formats.

## Future scope: earning with ads
Buyzz ships without ads. Anyone taking it forward can earn from it with Google AdMob:
- Native ad cards between products (the feed code already has a slot for one after every 6 products)
- A banner between the sub-category tiles and the product feed
- An optional rewarded video at checkout
- A native ad at the bottom of the Home screen
- Later, paid featured listings from real brands

Check the terms of every catalog data source before making money from it, and update the Privacy Policy and Terms screens.

## Why this is open
I could not take this all the way. Maybe you can.

## License
[MIT](LICENSE). It covers the code, not third-party product data or images.
