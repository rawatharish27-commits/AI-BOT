import { createReadStream, statSync } from "node:fs";
import { createServer } from "node:http";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = dirname(fileURLToPath(import.meta.url));
const apk = resolve(root, "../app/build/outputs/apk/debug/app-debug.apk");
const port = Number(process.env.PORT ?? 4173);

createServer((request, response) => {
  const path = new URL(request.url ?? "/", "http://localhost").pathname;
  if (path === "/app-debug.apk") {
    try {
      const size = statSync(apk).size;
      response.writeHead(200, {
        "Content-Type": "application/vnd.android.package-archive",
        "Content-Length": size,
        "Content-Disposition": 'attachment; filename="smc-trading-debug.apk"',
        "Cache-Control": "no-store",
      });
      createReadStream(apk).pipe(response);
    } catch (error) {
      console.error("Could not serve the built APK:", error);
      response.writeHead(404, { "Content-Type": "text/plain; charset=utf-8" });
      response.end("APK not found. Build :app:assembleDebug first.");
    }
    return;
  }
  if (path !== "/" && path !== "/index.html") {
    response.writeHead(404, { "Content-Type": "text/plain; charset=utf-8" });
    response.end("Not found");
    return;
  }
  response.writeHead(200, {
    "Content-Type": "text/html; charset=utf-8",
    "Cache-Control": "no-store",
  });
  createReadStream(resolve(root, "index.html")).pipe(response);
}).listen(port, "0.0.0.0", () => {
  console.log(`SMC browser preview listening on 0.0.0.0:${port}`);
});
