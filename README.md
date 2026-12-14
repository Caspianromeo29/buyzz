# Buyzz

A shopping simulator for Android. Browse, add to cart and place orders with no real payment. All the feel of shopping, none of the spending.

## Built with
- Kotlin and Jetpack Compose
- Google Sign-In, Firebase Authentication and Google Drive

## Setup
1. Create your own Firebase project and put `google-services.json` in the `app` folder.
2. Set your own web client ID (`default_web_client_id`) in `app/src/main/res/values/strings.xml`.
3. Add `SERVER_HOST=your.server.address` to `local.properties`.
4. Your server provides the catalog on port 8081 and the help form on port 8083. Server files and the full catalog are not included in this repository.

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
