# Server guide

The app reads its catalog from your own server, set by `SERVER_HOST` in `local.properties`.

| What | Address |
|---|---|
| Catalog files | `http://SERVER_HOST:8081/v1/` |
| Product images | `http://SERVER_HOST:8081/img/` |
| Sub-category tiles | `http://SERVER_HOST:8081/tiles/` |
| Help form | `http://SERVER_HOST:8083/help` |

Any static file server can serve port 8081.

## v1/index.json

```json
{
  "subcategories": [
    {
      "key": "grocery_rice",
      "category": "Groceries",
      "sub": "Atta, Rice & Dals",
      "count": 1,
      "hidden": false,
      "tile": "grocery_rice.webp",
      "tile_light": "grocery_rice_light.webp"
    }
  ]
}
```

`category` is one of: Groceries, Fashion, Electronics, Home & Decor, Beauty, Bikes, Cars, Furniture, Toys.

`sub` must match the sub-category name used in the app.

## v1/{key}.json

One file per sub-category, holding a list of products.

```json
[
  {
    "id": "g1",
    "name": "Basmati Rice",
    "brand": "Example Brand",
    "sub": "Atta, Rice & Dals",
    "quantity": "5 kg",
    "price": 499,
    "mrp": 599,
    "images": ["g1_1.webp", "g1_2.webp"],
    "thumb": "g1_thumb.webp",
    "description": "Long grain rice.",
    "rating": 4.3,
    "rating_count": 120,
    "specs": [["Weight", "5 kg"]],
    "sections": [{ "title": "Details", "rows": [["Type", "Basmati"]] }],
    "delivery_days": 2,
    "free_delivery": true,
    "offers": ["10% off on first order"],
    "credits": ["Image source and licence"],
    "source": "example"
  }
]
```

`id`, `name` and at least one image are required. Products without them are skipped. Prices are whole rupees.

## v1/search.json

A list of `[id, name, key]` entries.

```json
[["g1", "Basmati Rice", "grocery_rice"]]
```

## Help form

The app sends a `POST` with JSON fields `subject`, `message`, `app`, `email` and an optional Base64 `screenshot`. Reply with status 200 on success.

## Data rights

Use only product data and images you are allowed to use, and put the required attribution in `credits`.
