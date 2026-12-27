<?php
$socket = @fsockopen('127.0.0.1', 18082, $number, $message, 1);
if ($socket !== false) {
    fclose($socket);
    header('Cache-Control: no-store');
    header('Location: book-creature/login.xhtml', true, 302);
    exit;
}
http_response_code(503);
header('Cache-Control: no-store');
header('Retry-After: 30');
?>
<!DOCTYPE html>
<html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Книжные существа</title>
<style>body{font:16px system-ui,sans-serif;background:#f6f7f4;color:#293b30;margin:0;display:grid;min-height:100vh;place-items:center}main{max-width:32rem;background:#fff;border:1px solid #cdd8cf;border-radius:12px;padding:2rem;margin:1rem}h1{font-size:1.5rem}a{color:#3c704b}</style></head>
<body><main><h1>Книжные существа</h1><p>Приложение сейчас не запущено. Попробуйте открыть страницу позже.</p><a href="./">Обновить страницу</a></main></body></html>
