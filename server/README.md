# Server

Two small services on any Linux server.

## Catalog (port 8081)
1. Install nginx.
2. Put your catalog in `/home/ubuntu/catalog-data` using the layout in the [server guide](../docs/CATALOG.md).
3. Copy `nginx-catalog.conf` to `/etc/nginx/sites-enabled/` and reload nginx.

## Help form (port 8083)
1. Install Flask and gunicorn.
2. Copy `app.py` to `/home/ubuntu/help-api/`.
3. Copy `help-api.env.example` to `/home/ubuntu/help-api.env`, fill it in and run `chmod 600` on it.
4. Copy `help-api.service` to `/etc/systemd/system/`, then run `sudo systemctl enable --now help-api`.

Messages and screenshots are deleted after 7 days. Both services use plain HTTP, so put them behind HTTPS before collecting real user data.
