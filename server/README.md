# KitchenLab server

Keeps a copy of everything in the app, photos included. It needs only Docker, on Intel or ARM.

## Start

1. Copy [compose.yaml](compose.yaml) into a folder of its own.
2. Make two keys with `openssl rand -hex 32` and put them in `KITCHENLAB_KEYS`: `app` for the real app and `test` for the test app. Each key has data of its own.
3. Run `docker compose up -d`.
4. Point your reverse proxy with HTTPS at port 8080. `https://<your address>/health` then says that the server is running.

The image is public, so no login or token is needed. All data is in the `data` folder next to `compose.yaml`: back up that folder while the container is stopped.

## Update

```sh
docker compose pull && docker compose up -d
```

## Change a key

Change it in `compose.yaml`, keep the name before the colon, and run `docker compose up -d`. The name decides which data the key opens.

## Bring back something deleted

Old versions and deleted items are kept for 90 days, with their photos.

```sh
docker exec kitchenlab kitchenlab-server deleted             # lists what can be brought back
docker exec kitchenlab kitchenlab-server restore app <id>    # brings it back, with the photos deleted together with it
```
