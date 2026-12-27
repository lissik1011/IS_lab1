<?php
// Only forward this application's path to the local WildFly instance.
$prefix = '/~s466560/is/lab1/book-creature';
$uri = $_SERVER['REQUEST_URI'] ?? '';
$path = parse_url($uri, PHP_URL_PATH);
if (!is_string($path) || !preg_match('#^/~s466560/is/lab1/book-creature(?:/|$)#', $path)) {
    http_response_code(404);
    exit;
}
$method = $_SERVER['REQUEST_METHOD'] ?? 'GET';
if (!in_array($method, ['GET', 'HEAD', 'POST'], true) || preg_match('/[\r\n]/', $uri)) {
    http_response_code(405);
    exit;
}
$socket = @fsockopen('127.0.0.1', 18082, $number, $message, 3);
if ($socket === false) {
    http_response_code(503);
    header('Content-Type: text/plain; charset=utf-8');
    echo 'Приложение сейчас не запущено.';
    exit;
}
stream_set_timeout($socket, 30);
$body = file_get_contents('php://input');
$request = $method . ' ' . $uri . " HTTP/1.0\r\nHost: se.ifmo.ru\r\nX-Forwarded-Host: se.ifmo.ru\r\nX-Forwarded-Proto: https\r\nX-Forwarded-Port: 443\r\nConnection: close\r\n";
foreach (['HTTP_COOKIE' => 'Cookie', 'CONTENT_TYPE' => 'Content-Type', 'HTTP_FACES_REQUEST' => 'Faces-Request', 'HTTP_X_REQUESTED_WITH' => 'X-Requested-With', 'HTTP_ACCEPT' => 'Accept', 'HTTP_USER_AGENT' => 'User-Agent'] as $key => $name) {
    if (isset($_SERVER[$key]) && !preg_match('/[\r\n]/', $_SERVER[$key])) $request .= $name . ': ' . $_SERVER[$key] . "\r\n";
}
$request .= 'Content-Length: ' . strlen($body) . "\r\n\r\n" . $body;
while (strlen($request) > 0) {
    $written = fwrite($socket, $request);
    if ($written === false || $written === 0) { fclose($socket); http_response_code(502); exit; }
    $request = substr($request, $written);
}
$status = fgets($socket);
if (!$status || !preg_match('~^HTTP/\S+\s+(\d{3})~', $status, $matches)) { fclose($socket); http_response_code(502); exit; }
http_response_code((int) $matches[1]);
while (($line = fgets($socket)) !== false && trim($line) !== '') {
    if (strpos($line, ':') === false) continue;
    list($name, $value) = explode(':', rtrim($line, "\r\n"), 2);
    if (in_array(strtolower($name), ['connection', 'transfer-encoding', 'content-length', 'keep-alive', 'server'], true)) continue;
    header($name . ':' . $value, strtolower($name) !== 'set-cookie');
}
fpassthru($socket);
fclose($socket);
