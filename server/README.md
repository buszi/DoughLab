# KitchenLab server

Keeps a copy of everything in the app, photos included. It needs only Docker, on Intel or ARM.

## Start

1. Copy [compose.yaml](compose.yaml) into a folder of its own.
2. Make two keys with `openssl rand -hex 32` and put them in `KITCHENLAB_KEYS`: `app` for the real app and `test` for the test app. Each key has data of its own.
3. Make a third key for `KITCHENLAB_BACKUP_KEY` and keep it in a password manager (see [Daily copies](#daily-copies)). Without copies, delete that line.
4. Run `docker compose up -d`.
5. Point your reverse proxy with HTTPS at port 8080. `https://<your address>/health` then says that the server is running.

The image is public, so no login or token is needed. All data is in the `data` folder next to `compose.yaml`.

## Daily copies

Once a day the server writes an encrypted copy of everything into the `backups` folder, while it keeps running. Mirror that folder to another place, such as a cloud drive, deletions included.

- `kitchenlab-<date>.db.gz.age` is the database, with the old versions and deleted items of the last 90 days. The last 7 are kept, and the oldest is deleted only after a new one was made and checked.
- `photos` holds each photo once. A photo's copy is deleted when none of the 7 needs it.

**Without `KITCHENLAB_BACKUP_KEY`, nobody can open the copies**, so don't keep it only on the server.

If you change the key, everything is copied again with the new one. Database copies made before that still need the old one until they are replaced, and their photos the new one.

`docker logs kitchenlab` says when a copy was made or failed.

### Fill an empty server from the copies

1. Put `compose.yaml` with the same `KITCHENLAB_BACKUP_KEY` and the `backups` folder into a folder of their own. On the same server, run `docker compose down` and move everything out of the `data` folder.
2. Run this. A date at the end, such as `2026-12-31`, takes the copy of that day instead of the latest.

   ```sh
   docker compose run --rm kitchenlab kitchenlab-server recover
   ```

3. Run `docker compose up -d`. The phone then sends whatever is newer.

### Open a copy without the server

The files use the open [age](https://age-encryption.org) format, with the key as the passphrase:

```sh
age -d -o kitchenlab.db.gz kitchenlab-2026-12-31.db.gz.age && gunzip kitchenlab.db.gz
```

## Update

```sh
docker compose pull && docker compose up -d
```

## Change a key

Change it in `compose.yaml`, keep the name before the colon, and run `docker compose up -d`. The name decides which data the key opens.

## Bring back something deleted

Deleted items can be brought back in the app, in Settings > Trash. These commands do the same without the app. Old versions and deleted items are kept for 90 days, with their photos.

```sh
docker exec kitchenlab kitchenlab-server deleted             # lists what can be brought back
docker exec kitchenlab kitchenlab-server restore app <id>    # brings it back, with the photos deleted together with it
```
