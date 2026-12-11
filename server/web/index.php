<?php
declare(strict_types=1);
$allowed = [
    // The Speedport uplink is the persistent VLAN 10 profile on eth0.
    'speedport' => ['label' => 'Speedport', 'iface' => 'eth0.10'],
    'handy' => ['label' => 'Handy / USB', 'iface' => 'usb0'],
    'hotspot' => ['label' => 'Handy-Hotspot / WLAN', 'iface' => 'wlan0'],
];
function runCommand(string $command): string { return trim((string)shell_exec($command . ' 2>/dev/null')); }
function adbCommand(string $command): string { return trim((string)shell_exec('sudo -n /usr/local/sbin/server-lan-adb ' . $command . ' 2>&1')); }
function interfaceUp(string $iface): bool {
    return (bool)preg_match('/\binet\s+\d+\.\d+\.\d+\.\d+\//', runCommand('ip -4 -o addr show dev ' . escapeshellarg($iface)));
}
function interfaceTraffic(string $iface): array {
    $safe = escapeshellarg($iface);
    $rx = runCommand("cat /sys/class/net/{$safe}/statistics/rx_bytes");
    $tx = runCommand("cat /sys/class/net/{$safe}/statistics/tx_bytes");
    return ['rx_bytes' => ctype_digit($rx) ? (int)$rx : 0, 'tx_bytes' => ctype_digit($tx) ? (int)$tx : 0];
}
function usbTetheringState(): array {
    $functions = adbCommand('shell svc usb getFunctions');
    return ['on' => str_contains(strtolower($functions), 'rndis'), 'functions' => $functions ?: 'nicht erreichbar'];
}
function phoneBattery(): array {
    $raw = adbCommand('shell dumpsys battery');
    if (!$raw || str_contains(strtolower($raw), 'no devices')) return ['available' => false];
    preg_match('/(?:^|\n)\s*level:\s*(\d+)/', $raw, $level);
    preg_match('/(?:^|\n)\s*status:\s*(\d+)/', $raw, $status);
    preg_match('/(?:^|\n)\s*temperature:\s*(\d+)/', $raw, $temperature);
    $statusNames = [1 => 'unbekannt', 2 => 'wird geladen', 3 => 'entlädt', 4 => 'voll', 5 => 'voll'];
    if (!isset($level[1])) return ['available' => false];
    return ['available' => true, 'level' => (int)$level[1], 'status' => $statusNames[(int)($status[1] ?? 1)] ?? 'unbekannt', 'temperature_c' => isset($temperature[1]) ? round((int)$temperature[1] / 10, 1) : null];
}
function phoneWifiState(): array {
    $raw = adbCommand('shell settings get global wifi_on');
    if ($raw === '0') return ['state' => 'off', 'label' => 'WLAN aus'];
    if ($raw === '1') return ['state' => 'on', 'label' => 'WLAN an'];
    return ['state' => 'unknown', 'label' => 'WLAN nicht prüfbar (ADB)'];
}
if ($_SERVER['REQUEST_METHOD'] === 'POST' && ($_POST['action'] ?? '') === 'usb_tethering') {
    $wantOn = ($_POST['state'] ?? '') === 'on';
    $functions = $wantOn ? 'rndis,adb' : 'mtp,adb';
    $output = adbCommand('shell svc usb setFunctions ' . escapeshellarg($functions));
    usleep(700000);
    $state = usbTetheringState();
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode(['ok' => $state['on'] === $wantOn, 'state' => $state, 'message' => $output], JSON_UNESCAPED_UNICODE);
    exit;
}
function wifiQuality(string $iface): ?array {
    $raw = runCommand('iw dev ' . escapeshellarg($iface) . ' link');
    if (!$raw || str_contains($raw, 'Not connected')) return null;
    preg_match('/SSID:\s*(.+)/', $raw, $ssid);
    preg_match('/signal:\s*(-?\d+)\s*dBm/', $raw, $signal);
    preg_match('/tx bitrate:\s*([^\n]+)/', $raw, $rate);
    $dbm = isset($signal[1]) ? (int)$signal[1] : null;
    $bars = $dbm === null ? 0 : ($dbm >= -55 ? 4 : ($dbm >= -67 ? 3 : ($dbm >= -75 ? 2 : 1)));
    return ['ssid' => trim($ssid[1] ?? ''), 'signal_dbm' => $dbm, 'signal_bars' => str_repeat('▮', $bars) . str_repeat('▯', 4 - $bars), 'tx_bitrate' => trim($rate[1] ?? '')];
}
function interfaceDns(string $iface): ?string {
    $gateway = runCommand("ip -4 route show default | awk '\$5 == \"" . addslashes($iface) . "\" {print \$3; exit}'");
    if ($gateway) return $gateway;
    return null;
}
function resolveForInterface(string $iface, string $host): ?string {
    $dns = interfaceDns($iface);
    if (!$dns) return null;
    $ip = runCommand("dig +time=2 +tries=1 @" . escapeshellarg($dns) . " " . escapeshellarg($host) . " A +short | awk 'NR==1{print \$1}'");
    return filter_var($ip, FILTER_VALIDATE_IP, FILTER_FLAG_IPV4) ? $ip : null;
}
function httpsProbe(string $iface): array {
    if (!interfaceUp($iface)) return ['up' => false, 'http' => null, 'ok' => false];
    $ip = resolveForInterface($iface, 'example.com');
    $raw = $ip ? runCommand("curl -4 --interface " . escapeshellarg($iface) . " --resolve example.com:443:" . escapeshellarg($ip) . " -L -I --connect-timeout 1 --max-time 2 -sS -o /dev/null -w '%{http_code}' 'https://example.com'") : '';
    $http = ctype_digit($raw) ? (int)$raw : null;
    return ['up' => true, 'http' => $http, 'ok' => $http !== null && $http >= 200 && $http < 500];
}
function routeSummary(string $route): array {
    preg_match('/via (\S+)/', $route, $gateway);
    preg_match('/dev (\S+)/', $route, $iface);
    preg_match('/metric (\d+)/', $route, $metric);
    $metricValue = isset($metric[1]) ? (int)$metric[1] : null;
    if ($metricValue === null && isset($iface[1])) {
        $metricValue = (int)runCommand("ip -4 route show default | awk '\$5 == \"" . addslashes($iface[1]) . "\" {for(i=1;i<=NF;i++) if(\$i==\"metric\") {print \$(i+1); exit}}'");
    }
    return ['gateway' => $gateway[1] ?? null, 'iface' => $iface[1] ?? null, 'metric' => $metricValue ?: null];
}
$test = $_GET['test'] ?? '';
$result = null;
if (isset($allowed[$test])) {
    $iface = $allowed[$test]['iface'];
    if (interfaceUp($iface)) {
        $bytesToDownload = 1000000;
        $downloadIp = resolveForInterface($iface, 'speed.cloudflare.com');
        $samples = [];
        $download = function (int $bytes) use ($iface, $downloadIp): string {
            if (!$downloadIp) return '';
            $cacheBust = rawurlencode((string)microtime(true));
            return runCommand("curl -4 --interface " . escapeshellarg($iface) . " --resolve speed.cloudflare.com:443:" . escapeshellarg($downloadIp) . " -L --max-time 30 -o /dev/null -sS -w '%{speed_download} %{time_total} %{http_code}' 'https://speed.cloudflare.com/__down?bytes=" . $bytes . "&r=" . $cacheBust . "'");
        };
        for ($i = 0; $i < 3; $i++) {
            $raw = $download($bytesToDownload);
            [$bytes, $seconds, $http] = array_pad(preg_split('/\s+/', $raw), 3, '0');
            if (is_numeric($bytes) && (float)$bytes > 0 && ctype_digit((string)$http) && (int)$http >= 200 && (int)$http < 400 && (float)$seconds > 0) {
                $samples[] = ['mbps' => ((float)$bytes * 8) / ((float)$seconds * 1000000), 'seconds' => (float)$seconds, 'bytes' => (int)$bytes, 'http' => (int)$http];
            }
        }
        $valid = count($samples) > 0 && count(array_filter($samples, fn($s) => $s['http'] >= 200 && $s['http'] < 400)) === count($samples);
        $speeds = array_column($samples, 'mbps'); sort($speeds);
        $median = $speeds ? $speeds[(int)floor((count($speeds) - 1) / 2)] : 0;
        $result = $valid
            ? ['label' => $allowed[$test]['label'], 'ok' => true, 'mbps' => round($median, 2), 'min_mbps' => round(min($speeds), 2), 'max_mbps' => round(max($speeds), 2), 'samples' => count($samples), 'seconds' => round(array_sum(array_column($samples, 'seconds')), 2), 'bytes' => array_sum(array_column($samples, 'bytes')), 'http' => 200, 'wifi' => $iface === 'wlan0' ? wifiQuality($iface) : null]
            : ['label' => $allowed[$test]['label'], 'ok' => false, 'error' => $iface . ' ist erreichbar, aber der Downloadtest lieferte keine gültige Messung', 'bytes' => (int)$bytesToDownload, 'http' => ctype_digit((string)$http) ? (int)$http : null, 'wifi' => $iface === 'wlan0' ? wifiQuality($iface) : null];
    }
}
$active = [];
foreach ($allowed as $key => $entry) {
    $up = interfaceUp($entry['iface']);
    $active[$key] = $entry + ['probe' => $test ? ['up' => $up, 'http' => null, 'ok' => $up] : httpsProbe($entry['iface'])];
}
$route = runCommand("ip route get 1.1.1.1 | head -1");
$routeInfo = routeSummary($route);
$wifi = wifiQuality('wlan0');
$trafficIfaces = ['eth0.10' => 'Speedport', 'eth0.20' => 'VLAN 20', 'usb0' => 'Handy / USB', 'wlan0' => 'Handy-Hotspot / WLAN', 'eth0' => 'Gesamt'];
$traffic = [];
foreach ($trafficIfaces as $iface => $label) {
    $traffic[$iface] = ['label' => $label, 'up' => interfaceUp($iface)] + interfaceTraffic($iface);
}
$usbTethering = usbTetheringState();
$battery = phoneBattery();
$phoneWifi = phoneWifiState();
if (($_GET['format'] ?? '') === 'json') {
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode(['active' => array_keys(array_filter($active, fn($e) => $e['probe']['up'])), 'route' => $route, 'route_info' => $routeInfo, 'wifi' => $wifi, 'phone_wifi' => $phoneWifi, 'connections' => $active, 'traffic' => $traffic, 'usb_tethering' => $usbTethering, 'battery' => $battery, 'result' => $result], JSON_UNESCAPED_UNICODE);
    exit;
}
?><!doctype html>
<html lang="de"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>RPI Uplink Switcher – Internetzugänge</title>
<style>body{font:16px system-ui;background:#111827;color:#e5e7eb;max-width:980px;margin:40px auto;padding:0 20px}h1{font-size:28px}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:16px;align-items:stretch}.card{background:#1f2937;border:1px solid #374151;border-radius:14px;padding:20px;display:flex;flex-direction:column;min-width:0}.card.measuring{border-color:#0e7490}.card h2{margin:0 0 12px;height:58px;line-height:1.25}.card p{margin:8px 0}.card .muted{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.card .wifi{min-height:24px}.card .health{min-height:24px}.card .status{min-height:100px;display:flex;flex-direction:column;justify-content:flex-start;padding-top:4px}.card .run{margin-top:auto}.muted{color:#9ca3af}.value{font-size:34px;font-weight:700;color:#67e8f9;line-height:1.1}.ok{color:#86efac}.bad{color:#fca5a5}button{background:#0891b2;color:white;border:0;border-radius:8px;padding:10px 14px;font-weight:600;cursor:pointer}button:disabled{opacity:.5}code{color:#a7f3d0}.route{background:#172033;border-radius:10px;padding:12px;margin-bottom:18px;overflow-wrap:anywhere}@media(max-width:600px){body{margin:20px auto;padding:0 12px}h1{font-size:24px}.grid{grid-template-columns:1fr}.card{padding:16px}.route{font-size:14px}}
@media(max-width:600px){body{max-width:none;margin:12px auto;padding:0 10px;overflow-x:hidden}.grid{grid-template-columns:1fr;gap:12px}.card{padding:14px;border-radius:12px}.card h2{height:auto;min-height:42px;font-size:22px}.card .status{min-height:76px}.route{font-size:13px}.route code{white-space:normal;overflow-wrap:anywhere}#traffic{table-layout:fixed;font-size:12px}#traffic th,#traffic td{padding:6px 4px!important;vertical-align:top;overflow-wrap:anywhere}#traffic th:nth-child(1),#traffic td:nth-child(1){width:29%}#traffic th:nth-child(2),#traffic td:nth-child(2){width:20%}#traffic th:nth-child(3),#traffic td:nth-child(3),#traffic th:nth-child(4),#traffic td:nth-child(4){width:16%}#traffic th:nth-child(5),#traffic td:nth-child(5){width:19%}button{width:100%;min-height:44px;font-size:15px}.value{font-size:28px}}
</style></head>
<body><h1>Internet-Zugänge</h1><div class="route">Aktuelle Standardroute: <code id="route"><?=htmlspecialchars($route)?></code><br><span id="routeState" class="muted">Status wird geprüft …</span></div>
<section class="card" style="margin-bottom:18px"><h2 style="height:auto">Datenverkehr</h2><p class="muted">Getrennt nach Internet, internem VLAN und Gesamtverkehr.</p><div style="overflow-x:auto"><table id="traffic" style="width:100%;border-collapse:collapse"><thead><tr style="text-align:left"><th style="padding:8px">Bereich / Ausgang</th><th style="padding:8px">Status</th><th style="padding:8px">Empfangen</th><th style="padding:8px">Gesendet</th><th style="padding:8px">Geglättete Rate</th></tr></thead><tbody></tbody></table></div></section>
<section class="card" style="margin-bottom:18px"><h2 style="height:auto">USB-Tethering</h2><p id="usbState" class="muted">Status wird geprüft …</p><button id="usbToggle" type="button">Status wird geprüft …</button></section>
<div class="grid" id="cards"><?php foreach ($active as $key => $entry): ?><div class="card" data-key="<?=$key?>"><h2><?=htmlspecialchars($entry['label'])?></h2><p class="muted">Schnittstelle <code><?=htmlspecialchars($entry['iface'])?></code></p><?php if ($key === 'hotspot' && $wifi): ?><p class="wifi muted">Signal <?=htmlspecialchars($wifi['signal_bars'])?> <?=htmlspecialchars((string)$wifi['signal_dbm'])?> dBm · <?=htmlspecialchars($wifi['tx_bitrate'])?></p><?php elseif ($key === 'hotspot'): ?><p class="wifi muted">Hotspot nicht verbunden</p><?php elseif ($key === 'handy'): ?><p id="batteryInline" class="wifi muted">Akku wird geprüft …</p><p id="phoneWifiInline" class="wifi muted">WLAN wird geprüft …</p><?php else: ?><p class="wifi muted">&nbsp;</p><?php endif; ?><p class="health muted">Prüfung läuft …</p><p class="status muted">bereit</p><button class="run" data-test="<?=$key?>" <?= $entry['probe']['up'] ? '' : 'disabled' ?>>Speedtest starten</button></div><?php endforeach; ?></div>
<p id="empty" class="muted" hidden>Aktuell ist kein bekannter Internetzugang aktiv.</p><p class="muted">Online-Status automatisch · Speedtests nur nach Klick · letzter Abruf: <span id="updated">–</span></p>
<script>
function esc(s){return String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
function bytes(n){n=Number(n)||0; const u=['B','KiB','MiB','GiB','TiB']; let i=0; while(n>=1024&&i<u.length-1){n/=1024;i++;} return (i? n.toFixed(1):Math.round(n))+' '+u[i];}
function rate(n){n=(Number(n)||0)*8; const u=['bit/s','Kbit/s','Mbit/s','Gbit/s']; let i=0; while(n>=1000&&i<u.length-1){n/=1000;i++;} return n.toFixed(n>=100?0:n>=10?1:2)+' '+u[i];}
let testing = false;
let previousTraffic = null;
let trafficHistory = {};
let usbOn = false;
async function refresh(){
  try { const data = await fetch('?format=json', {cache:'no-store'}).then(r=>r.json());
    document.querySelector('#route').textContent=data.route||'keine Route';
    const r=data.route_info||{}; document.querySelector('#routeState').textContent=r.iface ? 'Aktiv: '+r.iface+' · Gateway '+r.gateway+' · Metrik '+r.metric : 'Keine Standardroute';
    document.querySelector('#updated').textContent=new Date().toLocaleTimeString();
    const now=Date.now(), rows={internet:[],internal:[],gesamt:[]};
    const entries=Object.entries(data.traffic||{}).sort((a,b)=>(b[0]===data.route_info?.iface)-(a[0]===data.route_info?.iface));
    for (const [iface,e] of entries){ const old=previousTraffic?.[iface]; const dt=old?(now-old.time)/1000:0; const rawRx=old&&dt>0?Math.max(0,(e.rx_bytes-old.rx_bytes)/dt):0; const rawTx=old&&dt>0?Math.max(0,(e.tx_bytes-old.tx_bytes)/dt):0; const history=trafficHistory[iface]||{rx:[],tx:[]}; if(old&&dt>0){history.rx.push(rawRx); history.tx.push(rawTx); history.rx=history.rx.slice(-6); history.tx=history.tx.slice(-6);} const median=a=>{const x=[...a].sort((m,n)=>m-n); return x.length?x[Math.floor((x.length-1)/2)]:0;}; const rxRate=median(history.rx), txRate=median(history.tx); trafficHistory[iface]=history; const isDefault=iface===data.route_info?.iface, isInternal=iface==='eth0.20', isTotal=iface==='eth0'; const status=isTotal?'gesamt':(isInternal?'intern':(e.up?(isDefault?'online · aktiv genutzt':'online · nicht genutzt'):'offline')); const category=isTotal?'gesamt':(isInternal?'internal':'internet'); rows[category].push('<tr><td style="padding:8px"><code>'+esc(iface)+'</code> · '+esc(e.label)+(isDefault?' <span class="ok">(Standardroute)</span>':'')+'</td><td style="padding:8px" class="'+(isInternal||isTotal?'muted':(e.up?'ok':'muted'))+'">'+status+'</td><td style="padding:8px">'+bytes(e.rx_bytes)+'</td><td style="padding:8px">'+bytes(e.tx_bytes)+'</td><td style="padding:8px">↓ '+rate(rxRate)+'<br>↑ '+rate(txRate)+'</td></tr>'); }
    document.querySelector('#traffic tbody').innerHTML='<tr><th colspan="5" style="padding:8px;text-align:left;color:#67e8f9">Internet</th></tr>'+rows.internet.join('')+'<tr><th colspan="5" style="padding:8px;text-align:left;color:#a7f3d0">Intern</th></tr>'+rows.internal.join('')+'<tr><th colspan="5" style="padding:8px;text-align:left;color:#fbbf24">Gesamt</th></tr>'+rows.gesamt.join('');
    previousTraffic={}; for (const [iface,e] of Object.entries(data.traffic||{})) previousTraffic[iface]={rx_bytes:e.rx_bytes,tx_bytes:e.tx_bytes,time:now};
    usbOn=!!data.usb_tethering?.on; document.querySelector('#usbState').textContent=usbOn?'Aktiv · '+(data.usb_tethering.functions||'RNDIS'):'Aus · '+(data.usb_tethering?.functions||'nicht erreichbar'); const toggle=document.querySelector('#usbToggle'); toggle.textContent=usbOn?'USB-Tethering ausschalten':'USB-Tethering einschalten'; toggle.disabled=data.usb_tethering?.functions==='nicht erreichbar';
    const battery=data.battery||{}, batteryLine=document.querySelector('#batteryInline'); if(batteryLine) { batteryLine.style.display=battery.available?'block':'none'; if(battery.available) batteryLine.textContent='Akku '+battery.level+' % · '+battery.status+(battery.temperature_c===null?'':' · '+battery.temperature_c+' °C'); }
    const phoneWifi=data.phone_wifi||{}, phoneWifiLine=document.querySelector('#phoneWifiInline'); if(phoneWifiLine) { phoneWifiLine.textContent=phoneWifi.label||'WLAN nicht prüfbar (ADB)'; phoneWifiLine.className='wifi '+(phoneWifi.state==='off'?'ok':phoneWifi.state==='on'?'bad':'muted'); }
    for (const [key,e] of Object.entries(data.connections||{})){ const card=document.querySelector('[data-key="'+key+'"]'); if(!card) continue; const p=card.querySelector('.health'), q=e.probe||{}, b=card.querySelector('.run'); p.className='health '+(q.ok?'ok':'bad'); p.textContent=q.ok?'Online · HTTPS HTTP '+q.http:(q.up?'Interface aktiv, Internetprüfung fehlgeschlagen':'nicht verbunden'); if(b){b.disabled=!q.up; b.title=q.up?'Speedtest starten':'Kein Speedtest: Interface nicht verbunden';} const w=card.querySelector('.wifi'); if(w && key==='hotspot'){const x=data.wifi; w.className='wifi '+(x?'ok':'muted'); w.textContent=x?'WLAN an · Signal '+x.signal_bars+' '+x.signal_dbm+' dBm · '+x.tx_bitrate:'Hotspot nicht verbunden · WLAN-Zustand unbekannt';}}
  } catch(e){ document.querySelector('#routeState').textContent='Dashboard-Abfrage fehlgeschlagen'; }
}
document.querySelector('#usbToggle').addEventListener('click', async () => { const want=usbOn?'off':'on'; if(!confirm('USB-Tethering wirklich '+(want==='on'?'einschalten':'ausschalten')+'?')) return; const b=document.querySelector('#usbToggle'); b.disabled=true; b.textContent='Wird geändert …'; try { await fetch('',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:'action=usb_tethering&state='+want}); } finally { setTimeout(refresh,1200); } });
refresh(); setInterval(refresh,10000);
async function runTest(button, automatic=false){
  if (testing || button.disabled) return;
  const card = button.closest('.card'), status = card.querySelector('.status');
  testing = true;
  card.classList.add('measuring');
  document.querySelectorAll('.run').forEach(b => { b.disabled = true; b.title = 'Eine andere Messung läuft bereits'; });
  if (!automatic) status.textContent = 'Messung läuft …';
  try {
    const data = await fetch('?format=json&test=' + encodeURIComponent(button.dataset.test), {cache:'no-store'}).then(r => r.json());
    if (data.result?.ok) { const range = data.result.samples > 1 ? ' · ' + data.result.min_mbps + '–' + data.result.max_mbps + ' Mbit/s' : ''; status.innerHTML = '<strong class="value">' + data.result.mbps + ' Mbit/s</strong><br><span class="muted">' + data.result.seconds + ' s · ' + data.result.samples + ' Messung' + (data.result.samples === 1 ? '' : 'en') + range + '</span>'; }
    else if (data.result && !automatic) status.innerHTML = '<strong class="bad">Messung fehlgeschlagen</strong><br><span class="muted">' + esc(data.result.error || 'Keine gültige Messung') + '</span>';
    else if (!automatic) status.textContent = 'Zugang nicht verfügbar';
  } catch (e) { if (!automatic) status.textContent = 'Messung fehlgeschlagen'; }
  testing = false;
  card.classList.remove('measuring');
  document.querySelectorAll('.run').forEach(b => { b.disabled = false; b.title = ''; });
  refresh();
}
document.querySelectorAll('.run').forEach(button => button.addEventListener('click', () => runTest(button)));
async function autoMeasure(){
  if (testing) return;
  const buttons = [...document.querySelectorAll('.run')].filter(b => !b.disabled);
  for (const button of buttons) await runTest(button, true);
}
setTimeout(autoMeasure, 1500);
setInterval(autoMeasure, 600000);
</script></body></html>
