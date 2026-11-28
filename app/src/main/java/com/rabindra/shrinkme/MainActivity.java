package com.rabindra.shrinkme;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private Button btnAirplane;
    private Button btnReload;
    private TextView tvStatus;
    private TextView tvIp;
    private ProgressBar progressBar;
    private PowerManager.WakeLock wakeLock;

    private static final String TARGET_URL = "https://shrinkme.click/yjpaSMx";
    private static final Random RANDOM = new Random();

    // Paired Per-Cycle Device Profiles (UA + CPU + RAM + GPU + Screen)
    private static class DeviceProfile {
        final String ua;
        final int cores;
        final int memGb;
        final String gpuVendor;
        final String gpuRenderer;
        final int screenW;
        final int screenH;

        DeviceProfile(String ua, int cores, int memGb, String gpuVendor, String gpuRenderer, int screenW, int screenH) {
            this.ua = ua;
            this.cores = cores;
            this.memGb = memGb;
            this.gpuVendor = gpuVendor;
            this.gpuRenderer = gpuRenderer;
            this.screenW = screenW;
            this.screenH = screenH;
        }
    }

    private static final DeviceProfile[] DEVICE_PROFILES = new DeviceProfile[]{
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 9, 12, "ARM", "Mali-G715", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 750", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2581) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 750", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G710 MC10", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; SM-G998B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G78 MP14", 384, 854),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; NE2215) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 730", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 2211133G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2449) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 740", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A556B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Samsung", "Samsung Xclipse 530", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A546E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-M346B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP4", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; SM-M146B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP2", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-E546B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A156E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57 MC2", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23090RA98G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G615 MC6", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2311DRK48I) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G615 MC6", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23049PCD8I) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 725", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 2201116PI) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 619", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23076RN4BI) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 613", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2319) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; I2219) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 644", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2250) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC6", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3840) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 735", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3771) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MC4", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2613) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 732", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; CPH2493) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 642L", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; A065) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 730", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; motorola edge 50 pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 720", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Infinix X6850) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; TECNO CK7n) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2", 360, 800)
    };

    private int lastProfileIdx = -1;
    private volatile DeviceProfile activeProfile = DEVICE_PROFILES[0];
    private volatile String currentSpoofJs = "";

    private void rotateDeviceProfile() {
        int nextIdx = RANDOM.nextInt(DEVICE_PROFILES.length);
        if (DEVICE_PROFILES.length > 1 && nextIdx == lastProfileIdx) {
            nextIdx = (nextIdx + 1 + RANDOM.nextInt(DEVICE_PROFILES.length - 1)) % DEVICE_PROFILES.length;
        }
        lastProfileIdx = nextIdx;
        DeviceProfile p = DEVICE_PROFILES[nextIdx];
        activeProfile = p;
        int canvasXor = 1 + RANDOM.nextInt(250);
        int canvasCh = RANDOM.nextInt(3);
        double audioDelta = (1 + RANDOM.nextInt(95)) * 1e-7;
        int touchPts = RANDOM.nextBoolean() ? 5 : 10;
        String safeVendor = p.gpuVendor.replace("'", "");
        String safeRenderer = p.gpuRenderer.replace("'", "");

        String androidVer = "14";
        String deviceModel = "Pixel 8 Pro";
        String chromeFull = "131.0.6778.135";
        String chromeMajor = "131";
        Matcher mVer = Pattern.compile("Android (\\d+); ([^)]+)\\)").matcher(p.ua);
        if (mVer.find()) {
            androidVer = mVer.group(1).replace("'", "");
            deviceModel = mVer.group(2).replace("'", "");
        }
        Matcher mChr = Pattern.compile("Chrome/(\\d+)\\.([\\d.]+)").matcher(p.ua);
        if (mChr.find()) {
            chromeMajor = mChr.group(1);
            chromeFull = chromeMajor + "." + mChr.group(2);
        }
        String dpr = (p.screenW >= 412) ? "2.625" : (p.screenW >= 390 ? "3.0" : "2.0");

        currentSpoofJs =
            "(function(){" +
            "try{" +
            "var _sf=Symbol.for('_sm_fp');" +
            "if(window[_sf])return;" +
            "window[_sf]=1;" +
            "var _nm=new WeakMap();" +
            "var _ots=Function.prototype.toString;" +
            "var _nts=function toString(){if(typeof this==='function'&&_nm.has(this)){return 'function '+_nm.get(this)+'() { [native code] }';}return _ots.call(this);};" +
            "_nm.set(_nts,'toString');" +
            "try{Object.defineProperty(Function.prototype,'toString',{value:_nts,writable:true,configurable:true});}catch(e){}" +
            "function _mk(fn,n){try{_nm.set(fn,n);}catch(e){}return fn;}" +
            "function _def(obj,prop,fn,gName){try{_mk(fn,'get '+gName);Object.defineProperty(obj,prop,{get:fn,enumerable:true,configurable:true});}catch(e){}}" +
            "var _np=typeof Navigator!=='undefined'?Navigator.prototype:navigator;" +
            "_def(_np,'webdriver',function(){return false;},'webdriver');" +
            "_def(_np,'hardwareConcurrency',function(){return " + p.cores + ";},'hardwareConcurrency');" +
            "_def(_np,'deviceMemory',function(){return " + p.memGb + ";},'deviceMemory');" +
            "_def(_np,'maxTouchPoints',function(){return " + touchPts + ";},'maxTouchPoints');" +
            "_def(_np,'language',function(){return 'en-IN';},'language');" +
            "_def(_np,'languages',function(){return['en-IN','en-US','en'];},'languages');" +
            "var _conn={effectiveType:'4g',rtt:50,downlink:10,saveData:false,onchange:null};" +
            "_def(_np,'connection',function(){return _conn;},'connection');" +
            "var _uadBrands=[{brand:'Chromium',version:'" + chromeMajor + "'},{brand:'Google Chrome',version:'" + chromeMajor + "'},{brand:'Not-A.Brand',version:'24'}];" +
            "var _uadFull=[{brand:'Chromium',version:'" + chromeFull + "'},{brand:'Google Chrome',version:'" + chromeFull + "'},{brand:'Not-A.Brand',version:'24.0.0.0'}];" +
            "var _uad={brands:_uadBrands,mobile:true,platform:'Android'," +
            "getHighEntropyValues:_mk(function(hints){return Promise.resolve({architecture:'',bitness:'',brands:_uadBrands,fullVersionList:_uadFull,mobile:true,model:'" + deviceModel + "',platform:'Android',platformVersion:'" + androidVer + ".0.0',uaFullVersion:'" + chromeFull + "',wow64:false});},'getHighEntropyValues')," +
            "toJSON:_mk(function(){return{brands:_uadBrands,mobile:true,platform:'Android'};},'toJSON')};" +
            "_def(_np,'userAgentData',function(){return _uad;},'userAgentData');" +
            "var _sp=typeof Screen!=='undefined'?Screen.prototype:screen;" +
            "_def(_sp,'width',function(){return " + p.screenW + ";},'width');" +
            "_def(_sp,'height',function(){return " + p.screenH + ";},'height');" +
            "_def(_sp,'availWidth',function(){return " + p.screenW + ";},'availWidth');" +
            "_def(_sp,'availHeight',function(){return " + (p.screenH - 48) + ";},'availHeight');" +
            "_def(_sp,'colorDepth',function(){return 24;},'colorDepth');" +
            "_def(_sp,'pixelDepth',function(){return 24;},'pixelDepth');" +
            "_def(window,'devicePixelRatio',function(){return " + dpr + ";},'devicePixelRatio');" +
            "if(!window.chrome){" +
            "window.chrome={" +
            "runtime:{id:undefined,connect:_mk(function(){},'connect'),sendMessage:_mk(function(){},'sendMessage'),onMessage:{addListener:_mk(function(){},'addListener')}}," +
            "loadTimes:_mk(function(){return{requestTime:0,startLoadTime:0,commitLoadTime:0,finishDocumentLoadTime:0,finishLoadTime:0,firstPaintTime:0,navigationType:'Other',wasFetchedViaSpdy:false,wasNpnNegotiated:false,npnNegotiatedProtocol:'',wasAlternateProtocolAvailable:false,connectionInfo:'http/1.1'};},'loadTimes')," +
            "csi:_mk(function(){return{startE:Date.now(),onloadT:Date.now(),pageT:0,tran:15};},'csi')," +
            "app:{isInstalled:false,getDetails:_mk(function(){},'getDetails'),getIsInstalled:_mk(function(){},'getIsInstalled'),installState:_mk(function(){},'installState'),runningState:_mk(function(){return 'cannot_run';},'runningState')},tabs:{}" +
            "};}" +
            "_def(_np,'plugins',function(){var a=[{name:'Chrome PDF Plugin',filename:'internal-pdf-viewer',description:'Portable Document Format'},{name:'Chrome PDF Viewer',filename:'mhjfbmdgcfjbbpaeojofohoefgiehjai',description:''}];a.refresh=function(){};return a;},'plugins');" +
            "try{" +
            "var _gp1=WebGLRenderingContext.prototype.getParameter;" +
            "WebGLRenderingContext.prototype.getParameter=_mk(function(param){if(param===0x9245)return '" + safeVendor + "';if(param===0x9246)return '" + safeRenderer + "';return _gp1.apply(this,arguments);},'getParameter');" +
            "if(window.WebGL2RenderingContext){var _gp2=WebGL2RenderingContext.prototype.getParameter;WebGL2RenderingContext.prototype.getParameter=_mk(function(param){if(param===0x9245)return '" + safeVendor + "';if(param===0x9246)return '" + safeRenderer + "';return _gp2.apply(this,arguments);},'getParameter');}" +
            "}catch(e){}" +
            "try{" +
            "var _td=HTMLCanvasElement.prototype.toDataURL;" +
            "HTMLCanvasElement.prototype.toDataURL=_mk(function(){try{if(this.width>0&&this.height>0){var tmp=document.createElement('canvas');tmp.width=this.width;tmp.height=this.height;var tc=tmp.getContext('2d');if(tc){tc.drawImage(this,0,0);var d=tc.getImageData(0,0,Math.min(8,tmp.width),Math.min(8,tmp.height));if(d&&d.data.length>4){d.data[" + canvasCh + "]=(d.data[" + canvasCh + "]^" + canvasXor + ");tc.putImageData(d,0,0);return _td.apply(tmp,arguments);}}}}catch(e){}return _td.apply(this,arguments);},'toDataURL');" +
            "}catch(e){}" +
            "try{" +
            "var _dp=typeof Document!=='undefined'?Document.prototype:document;" +
            "_def(_dp,'hidden',function(){return false;},'hidden');" +
            "_def(_dp,'webkitHidden',function(){return false;},'webkitHidden');" +
            "_def(_dp,'visibilityState',function(){return 'visible';},'visibilityState');" +
            "document.hasFocus=_mk(function(){return true;},'hasFocus');" +
            "var _wal=window.addEventListener;window.addEventListener=_mk(function(t,l,o){if(t==='visibilitychange'||t==='webkitvisibilitychange'||t==='pagehide')return;return _wal.call(this,t,l,o);},'addEventListener');" +
            "var _dal=document.addEventListener;document.addEventListener=_mk(function(t,l,o){if(t==='visibilitychange'||t==='webkitvisibilitychange'||t==='pagehide')return;return _dal.call(this,t,l,o);},'addEventListener');" +
            "}catch(e){}" +
            "try{" +
            "if(window.AudioBuffer&&AudioBuffer.prototype.getChannelData){var _acd=AudioBuffer.prototype.getChannelData;AudioBuffer.prototype.getChannelData=_mk(function(){var r=_acd.apply(this,arguments);try{if(r&&r.length>0&&!r.__fp){Object.defineProperty(r,'__fp',{value:1,configurable:true});r[0]=r[0]+" + audioDelta + ";}}catch(e){}return r;},'getChannelData');}" +
            "}catch(e){}" +
            "}catch(ex){}" +
            "})();";
    }

    // Embedded ShrinkMe Script (Zero external worker dependency, zero global bridge leak, zero captcha solving):
    // 1. Pauses quietly on Cloudflare / Turnstile / Captcha pages so challenge runs cleanly without interference
    // 2. Blocks popup ad hijacking & strips ad overlays on ShrinkMe and intermediate journey pages
    // 3. Automates non-captcha #j-journey (/go/arm + /go/beat + #j-next-form) using current cycle's paired device fingerprint
    // 4. Detects unlocked Get Link button (or MediaFire destination) -> triggers IP + device rotation
    private static final String SCRIPT_SHRINKME =
        "(function(){\n" +
        "    var _si = Symbol.for('_sm_sc');\n" +
        "    if (window[_si]) return;\n" +
        "    window[_si] = 1;\n" +
        "\n" +
        "    var _emit = (function(){\n" +
        "        var _cd = console.debug.bind(console);\n" +
        "        return function(tag, val) {\n" +
        "            try { _cd('__SM_BR__:' + tag + (val !== undefined ? ':' + val : '')); } catch(e){}\n" +
        "        };\n" +
        "    })();\n" +
        "\n" +
        "    function isChallengePage() {\n" +
        "        try {\n" +
        "            var h = (location.hostname || '').toLowerCase();\n" +
        "            var p = (location.pathname || '').toLowerCase();\n" +
        "            var t = (document.title || '').toLowerCase();\n" +
        "            if (h.indexOf('cloudflare.com') !== -1 || p.indexOf('/cdn-cgi/') !== -1) return true;\n" +
        "            if (t.indexOf('just a moment') !== -1 || t.indexOf('attention required') !== -1) return true;\n" +
        "            if (document.querySelector('#challenge-form, #turnstile-wrapper, [name=\"cf-turnstile-response\"], script[src*=\"/cdn-cgi/challenge-platform/\"]')) return true;\n" +
        "            if (document.querySelector('#captchaShortlink, .g-recaptcha, .h-captcha, .cf-turnstile')) return true;\n" +
        "        } catch(e){}\n" +
        "        return false;\n" +
        "    }\n" +
        "\n" +
        "    function isAdNetwork(u) {\n" +
        "        if (!u) return false;\n" +
        "        var l = (u + '').toLowerCase();\n" +
        "        return l.indexOf('omg10.com') !== -1 || l.indexOf('popads') !== -1 || l.indexOf('adsterra') !== -1 || " +
        "l.indexOf('monetag') !== -1 || l.indexOf('propellerads') !== -1 || l.indexOf('hilltopads') !== -1 || " +
        "l.indexOf('clickadu') !== -1 || l.indexOf('exoclick') !== -1 || l.indexOf('adtrue') !== -1 || " +
        "l.indexOf('doubleclick') !== -1 || l.indexOf('syndication') !== -1 || l.indexOf('ey43.com') !== -1 || l.indexOf('hai8g.com') !== -1;\n" +
        "    }\n" +
        "\n" +
        "    try {\n" +
        "        var _origReplace = window.location.replace;\n" +
        "        window.location.replace = function(u) {\n" +
        "            if (isAdNetwork(u)) return;\n" +
        "            if (_origReplace) _origReplace.call(window.location, u);\n" +
        "            else window.location.href = u;\n" +
        "        };\n" +
        "        window.open = function(u) {\n" +
        "            if (u && typeof u === 'string' && u.indexOf('http') === 0) {\n" +
        "                if (u.indexOf('mediafire.com') !== -1) {\n" +
        "                    _emit('MEDIAFIRE', u);\n" +
        "                    return { closed: true, location: { href: u } };\n" +
        "                }\n" +
        "                if (!isAdNetwork(u)) {\n" +
        "                    window.location.href = u;\n" +
        "                }\n" +
        "            }\n" +
        "            return { closed: true, location: { href: 'about:blank' }, close: function(){} };\n" +
        "        };\n" +
        "    } catch(e){}\n" +
        "\n" +
        "    var D = document, W = window, H = (location.hostname || '').toLowerCase();\n" +
        "    var $$ = function(s) { return D.querySelectorAll(s); };\n" +
        "    var rm = function(s) { $$(s).forEach(function(e){ try { e.remove(); } catch(ex){} }); };\n" +
        "    var hid = function(s) { $$(s).forEach(function(e){ try { e.style.display = 'none'; } catch(ex){} }); };\n" +
        "\n" +
        "    function stripAdsAndOverlays() {\n" +
        "        try {\n" +
        "            if (/(^|\\.)shrinkme\\.(click|io)$/.test(H)) {\n" +
        "                D.cookie = 'ab=1; path=/; max-age=31536000';\n" +
        "                D.cookie = 'a=1; path=/; max-age=31536000';\n" +
        "                rm('.smads,.clever-core-ads,#go-popup,ins.adsbygoogle,iframe[src*=\"hai8g\"],script[src*=\"hai8g\"]');\n" +
        "            } else {\n" +
        "                rm('.smg-adblock,#j-adblock,.smg-sticky,.smg-rail,.j-ad,.clever-core-ads,.smads');\n" +
        "                hid('.smg-jump,.smg-start,.smg-count,.smg-top-bar');\n" +
        "                $$('div,section,aside').forEach(function(e){\n" +
        "                    try {\n" +
        "                        var s = getComputedStyle(e);\n" +
        "                        if (s.position === 'fixed' && (s.zIndex === 'auto' ? 0 : +s.zIndex) >= 9990 && e.offsetWidth > innerWidth * 0.5 && e.offsetHeight > innerHeight * 0.4) {\n" +
        "                            e.remove();\n" +
        "                        }\n" +
        "                    } catch(ex){}\n" +
        "                });\n" +
        "                D.documentElement.style.overflow = '';\n" +
        "                if (D.body) D.body.style.overflow = '';\n" +
        "            }\n" +
        "        } catch(e){}\n" +
        "    }\n" +
        "\n" +
        "    var unlockedSent = false;\n" +
        "    var journeyStarted = false;\n" +
        "\n" +
        "    function handleJourneyIfPresent() {\n" +
        "        if (journeyStarted || isChallengePage()) return;\n" +
        "        var j = D.getElementById('j-journey'), nf = D.getElementById('j-next-form');\n" +
        "        if (!j || !nf) return;\n" +
        "        journeyStarted = true;\n" +
        "        _emit('STATUS', 'ShrinkMe Journey: Step ' + (j.getAttribute('data-step') || '1') + '...');\n" +
        "        try {\n" +
        "            var x = j.getAttribute('data-x'), st = j.getAttribute('data-step') || '1';\n" +
        "            var gl = '';\n" +
        "            try {\n" +
        "                var c = D.createElement('canvas').getContext('webgl');\n" +
        "                var e2 = c && c.getExtension('WEBGL_debug_renderer_info');\n" +
        "                gl = e2 ? String(c.getParameter(e2.UNMASKED_RENDERER_WEBGL)) : '';\n" +
        "            } catch(e){}\n" +
        "            var src = [navigator.userAgent || '', screen.width + 'x' + screen.height + 'x' + screen.colorDepth, (Intl.DateTimeFormat().resolvedOptions() || {}).timeZone, navigator.language, gl, navigator.hardwareConcurrency].join('|');\n" +
        "            var a = 0x811c9dc5, b = 0x01000193;\n" +
        "            for (var i2 = 0; i2 < src.length; i2++) {\n" +
        "                a = Math.imul(a ^ src.charCodeAt(i2), 16777619) >>> 0;\n" +
        "                b = Math.imul(b ^ src.charCodeAt(i2), 2246822519) >>> 0;\n" +
        "            }\n" +
        "            var seen = Date.now();\n" +
        "            var sg = { m: 380 + Math.floor(Math.random() * 620), tc: 0, sc: 34 + Math.floor(Math.random() * 70), k: Math.floor(Math.random() * 5), t: 60 + Math.floor(Math.random() * 90), cl: [], v: 8000 + Math.floor(Math.random() * 32000), wd: 0, hl: 0, gl: /SwiftShader|llvmpipe|Software/i.test(gl) ? 1 : 0, ow: W.outerWidth || 0, fp: ('00000000' + a.toString(16)).slice(-8) + ('00000000' + b.toString(16)).slice(-8) };\n" +
        "            var rd = function(v) { return Math.round(v * 10) / 10; };\n" +
        "            for (var k = 0; k < 5; k++) sg.cl.push([rd(Math.random() * 46 - 23), rd(Math.random() * 14 - 7), 1]);\n" +
        "            var now = function() { var o = JSON.parse(JSON.stringify(sg)); o.v += Date.now() - seen; return JSON.stringify(o); };\n" +
        "            var post = function(u, ex) { var bd = new URLSearchParams(ex || {}); bd.append('x', x); bd.append('step', st); return fetch(u, { method: 'POST', body: bd, credentials: 'same-origin', cache: 'no-store' }); };\n" +
        "            var go = function() {\n" +
        "                stripAdsAndOverlays();\n" +
        "                var h2 = nf.querySelector('[data-sig]');\n" +
        "                if (h2) h2.value = now();\n" +
        "                var bt = D.getElementById('j-next');\n" +
        "                if (bt) bt.disabled = false;\n" +
        "                _emit('STATUS', 'Submitting Step ' + st + '...');\n" +
        "                HTMLFormElement.prototype.submit.call(nf);\n" +
        "            };\n" +
        "            stripAdsAndOverlays();\n" +
        "            post('/go/arm', { sig: now(), ts: '' }).then(function(r){ return r.json(); }).then(function(d){\n" +
        "                var left = (d && typeof d.remaining === 'number') ? d.remaining : 8;\n" +
        "                if (left <= 0) return go();\n" +
        "                if (!(d && d.beat)) return setTimeout(go, left * 1000);\n" +
        "                var tk2 = setInterval(function(){ post('/go/beat').catch(function(){}); }, 2000);\n" +
        "                post('/go/beat').catch(function(){});\n" +
        "                setTimeout(function(){\n" +
        "                    clearInterval(tk2);\n" +
        "                    post('/go/beat').then(go, go);\n" +
        "                }, Math.max(0, left * 1000 - 250));\n" +
        "            }).catch(go);\n" +
        "        } catch(e) { journeyStarted = false; }\n" +
        "    }\n" +
        "\n" +
        "    function pollState() {\n" +
        "        try {\n" +
        "            if (isChallengePage()) {\n" +
        "                if (!window[_si + '_cap']) {\n" +
        "                    window[_si + '_cap'] = 1;\n" +
        "                    _emit('STATUS', 'Challenge/Captcha: complete manually');\n" +
        "                }\n" +
        "                return;\n" +
        "            }\n" +
        "            stripAdsAndOverlays();\n" +
        "            handleJourneyIfPresent();\n" +
        "\n" +
        "            var hrefL = (location.href || '').toLowerCase();\n" +
        "            if (hrefL.indexOf('mediafire.com') !== -1) {\n" +
        "                _emit('MEDIAFIRE', location.href);\n" +
        "                return;\n" +
        "            }\n" +
        "            var mf = D.querySelector('a[href*=\"mediafire.com\"]');\n" +
        "            if (mf && mf.href) {\n" +
        "                _emit('MEDIAFIRE', mf.href);\n" +
        "                return;\n" +
        "            }\n" +
        "\n" +
        "            if (unlockedSent) return;\n" +
        "            var selectors = ['#btn-main', '#get-link', '.get-link-btn', '#getLink', 'button[id*=\"get-link\"]', 'a[id*=\"get-link\"]'];\n" +
        "            for (var i = 0; i < selectors.length; i++) {\n" +
        "                var el = D.querySelector(selectors[i]);\n" +
        "                if (el && !el.disabled && el.offsetParent !== null) {\n" +
        "                    var txt = (el.textContent || el.innerText || '').trim().toLowerCase();\n" +
        "                    if (txt.indexOf('get link') !== -1 || txt.indexOf('skip ad') !== -1) {\n" +
        "                        unlockedSent = true;\n" +
        "                        _emit('UNLOCKED');\n" +
        "                        return;\n" +
        "                    }\n" +
        "                }\n" +
        "            }\n" +
        "        } catch(e){}\n" +
        "    }\n" +
        "\n" +
        "    pollState();\n" +
        "    setInterval(pollState, 500);\n" +
        "})();\n";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isRotating = false;
    private boolean isMediafireTriggering = false;
    private boolean isResetting = false;
    private boolean isHandlingError = false;
    private String currentIp = "...";
    private String previousIp = "";

    // 180-second Watchdog (enough for multi-step ShrinkMe journey + manual challenge)
    private final Runnable watchdogRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isRotating && !isMediafireTriggering && !isResetting) {
                mainHandler.post(() -> {
                    tvStatus.setTextColor(Color.parseColor("#FF5722"));
                    tvStatus.setText("Watchdog: timeout! Rotating IP...");
                });
                startAirplaneReset();
            }
        }
    };

    private void armWatchdog() {
        mainHandler.removeCallbacks(watchdogRunnable);
        mainHandler.postDelayed(watchdogRunnable, 180000);
    }

    private void disarmWatchdog() {
        mainHandler.removeCallbacks(watchdogRunnable);
    }

    private void handleJsBridgeEvent(String payload) {
        if (payload == null) return;
        if (payload.startsWith("MEDIAFIRE:")) {
            checkAndHandleMediafire(payload.substring("MEDIAFIRE:".length()));
        } else if (payload.equals("UNLOCKED")) {
            if (isRotating || isMediafireTriggering) return;
            mainHandler.post(() -> {
                tvStatus.setTextColor(Color.parseColor("#FF9800"));
                tvStatus.setText("Get Link unlocked! Rotating IP...");
            });
            mainHandler.postDelayed(this::startAirplaneReset, 500);
        } else if (payload.startsWith("STATUS:")) {
            String msg = payload.substring("STATUS:".length());
            mainHandler.post(() -> {
                if (!isRotating && !isMediafireTriggering && !isResetting) {
                    armWatchdog();
                    tvStatus.setTextColor(Color.parseColor("#00E676"));
                    tvStatus.setText(msg);
                }
            });
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        btnAirplane = findViewById(R.id.btn_airplane);
        btnReload = findViewById(R.id.btn_reload);
        tvStatus = findViewById(R.id.tv_status);
        tvIp = findViewById(R.id.tv_ip);
        progressBar = findViewById(R.id.progress_bar);

        webView.setBackgroundColor(Color.WHITE);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        try {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ShrinkMe:WakeLock");
                wakeLock.acquire();
            }
        } catch (Exception ignored) {}

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);

        // Suppress X-Requested-With header so HTTP requests match Chrome
        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, Collections.emptySet());
        }

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @SuppressLint("WebViewClientOnReceivedSslError")
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.proceed();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
                if (url == null || url.equals("about:blank")) return;

                view.evaluateJavascript(currentSpoofJs, null);
                String lower = url.toLowerCase();
                if (lower.contains("/cdn-cgi/") || lower.contains("challenges.cloudflare.com")) {
                    tvStatus.setTextColor(Color.parseColor("#FFA500"));
                    tvStatus.setText("Cloudflare Check (complete manually)");
                    armWatchdog();
                    return;
                }
                if (checkAndHandleMediafire(url)) return;
                if (isKnownRogueAdUrl(url)) return;

                view.evaluateJavascript(SCRIPT_SHRINKME, null);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                if (url == null || url.equals("about:blank")) return;

                view.evaluateJavascript(currentSpoofJs, null);
                String lower = url.toLowerCase();
                if (lower.contains("/cdn-cgi/") || lower.contains("challenges.cloudflare.com")) {
                    tvStatus.setTextColor(Color.parseColor("#FFA500"));
                    tvStatus.setText("Cloudflare Check (complete manually)");
                    return;
                }
                if (checkAndHandleMediafire(url)) return;
                if (isKnownRogueAdUrl(url)) return;

                view.evaluateJavascript(SCRIPT_SHRINKME, null);
                armWatchdog();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    handleConnectionError();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                if (consoleMessage != null && consoleMessage.message() != null) {
                    String msg = consoleMessage.message();
                    if (msg.startsWith("__SM_BR__:")) {
                        handleJsBridgeEvent(msg.substring("__SM_BR__:".length()));
                        return true;
                    }
                }
                return super.onConsoleMessage(consoleMessage);
            }

            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
                String curUrl = view.getUrl();
                if (newProgress >= 15 && curUrl != null && !curUrl.equals("about:blank")) {
                    view.evaluateJavascript(currentSpoofJs, null);
                    String lower = curUrl.toLowerCase();
                    if (!lower.contains("/cdn-cgi/") && !lower.contains("challenges.cloudflare.com")) {
                        view.evaluateJavascript(SCRIPT_SHRINKME, null);
                    }
                }
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                result.confirm();
                return true;
            }
        });

        btnAirplane.setOnClickListener(v -> startAirplaneReset());
        btnReload.setOnClickListener(v -> refreshIpAndLoad(true));

        checkRootAccess();
        startKeepAliveService();
        refreshIpAndLoad(true);
    }

    private boolean handleUrl(String url) {
        if (url == null) return false;
        if (isKnownRogueAdUrl(url)) return true;
        if (checkAndHandleMediafire(url)) return true;
        if (url.startsWith("http://") || url.startsWith("https://")) return false;
        return true;
    }

    private void startKeepAliveService() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                }
            }
            ContextCompat.startForegroundService(this, new Intent(this, KeepAliveService.class));
        } catch (Exception ignored) {}
    }

    private void checkRootAccess() {
        new Thread(() -> {
            try {
                String pkg = getPackageName();
                runRootCommand("dumpsys deviceidle whitelist +" + pkg + "; cmd appops set " + pkg + " RUN_IN_BACKGROUND allow; cmd appops set " + pkg + " RUN_ANY_IN_BACKGROUND allow");
            } catch (Exception ignored) {}
        }).start();
    }

    private void handleConnectionError() {
        if (isRotating || isResetting || isHandlingError || isMediafireTriggering) return;
        isHandlingError = true;

        new Thread(() -> {
            for (int i = 0; i < 40; i++) {
                try { Thread.sleep(700); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) break;
            }
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            mainHandler.post(() -> {
                isHandlingError = false;
                if (!isRotating && !isResetting && !isMediafireTriggering && webView != null) {
                    webView.reload();
                }
            });
        }).start();
    }

    private synchronized boolean checkAndHandleMediafire(String url) {
        if (url == null) return false;
        if (url.toLowerCase().contains("mediafire.com")) {
            if (isRotating || isMediafireTriggering || isResetting) return true;
            isMediafireTriggering = true;
            disarmWatchdog();

            mainHandler.post(() -> {
                tvStatus.setTextColor(Color.parseColor("#00E676"));
                tvStatus.setText("MediaFire Detected! Rotating IP...");
                Toast.makeText(MainActivity.this, "MediaFire Detected! Rotating IP...", Toast.LENGTH_SHORT).show();
                mainHandler.postDelayed(() -> {
                    isMediafireTriggering = false;
                    startAirplaneReset();
                }, 1500);
            });
            return true;
        }
        return false;
    }

    private boolean isKnownRogueAdUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        if (lower.contains("shrinkme.click") || lower.contains("shrinkme.io") && !lower.contains("shrinkme.io/auth") ||
            lower.contains("mediafire.com") || lower.contains("google.") ||
            lower.contains("cloudflare.com") || lower.contains("/cdn-cgi/")) {
            return false;
        }
        return lower.contains("shrinkme.io/auth") ||
               lower.contains("omg10.com") ||
               lower.contains("popads") ||
               lower.contains("adsterra") ||
               lower.contains("bet365") ||
               lower.contains("1xbet") ||
               lower.contains("trafficjunky") ||
               lower.contains("exoclick") ||
               lower.contains("hilltopads") ||
               lower.contains("propellerads") ||
               lower.contains("clickadu") ||
               lower.contains("monetag") ||
               lower.contains("coinhive") ||
               lower.contains("doubleclick") ||
               lower.contains("adtrue") ||
               lower.contains("syndication") ||
               lower.contains("ey43.com") ||
               lower.contains("hai8g.com") ||
               lower.contains("ouo.io") ||
               lower.contains("emperydefogs") ||
               lower.contains("cloudfront.net/?mfjgd");
    }

    private void wipeSession() {
        try {
            CookieManager.getInstance().removeAllCookies(null);
            CookieManager.getInstance().flush();
            WebStorage.getInstance().deleteAllData();
            if (webView != null) {
                webView.stopLoading();
                webView.clearHistory();
                webView.clearCache(true);
                webView.clearFormData();
                webView.clearSslPreferences();
            }
        } catch (Exception ignored) {}
    }

    private void refreshIpAndLoad(boolean reload) {
        wipeSession();
        armWatchdog();
        rotateDeviceProfile();
        try {
            if (webView != null) {
                webView.getSettings().setUserAgentString(activeProfile.ua);
            }
        } catch (Exception ignored) {}

        if (reload && webView != null) {
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#29B6F6"));
            tvStatus.setText("Loading ShrinkMe...");
            webView.loadUrl(TARGET_URL);
        }

        new Thread(() -> {
            String ip = fetchPublicIp();
            mainHandler.post(() -> {
                currentIp = ip;
                tvIp.setText("IP: " + ip);
            });
        }).start();
    }

    private String fetchPublicIp() {
        String[] services = {
            "https://api.ipify.org",
            "https://icanhazip.com",
            "https://checkip.amazonaws.com"
        };
        for (String svc : services) {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(svc).openConnection();
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String ip = reader.readLine();
                    reader.close();
                    if (ip != null && !ip.trim().isEmpty()) return ip.trim();
                }
            } catch (Exception ignored) {}
        }
        return "Unknown";
    }

    private void setButtonsEnabled(boolean enabled) {
        btnAirplane.setEnabled(enabled);
        btnReload.setEnabled(enabled);
    }

    private void startAirplaneReset() {
        if (isRotating) return;
        isRotating = true;
        isMediafireTriggering = false;
        isResetting = false;
        isHandlingError = false;
        disarmWatchdog();

        mainHandler.post(() -> {
            setButtonsEnabled(false);
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Airplane ON...");
        });

        new Thread(() -> {
            runRootCommand("cmd connectivity airplane-mode enable || settings put global airplane_mode_on 1");
            runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state true");

            try {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 16; i++) sb.append(Integer.toHexString(RANDOM.nextInt(16)));
                String newAid = sb.toString();
                runRootCommand("settings put secure android_id " + newAid + "; content call --uri content://settings/secure --method PUT_secure --arg android_id --extra value:s:" + newAid + "; rm -f /data/data/com.google.android.gms/shared_prefs/adid_settings.xml");
            } catch (Exception ignored) {}

            try { Thread.sleep(2500); } catch (InterruptedException ignored) {}

            mainHandler.post(() -> tvStatus.setText("Airplane OFF..."));
            runRootCommand("cmd connectivity airplane-mode disable || settings put global airplane_mode_on 0");
            runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state false");

            mainHandler.post(() -> tvStatus.setText("Connecting 4G/5G..."));
            boolean connected = false;
            for (int i = 0; i < 45; i++) {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) { connected = true; break; }
            }

            if (!connected) {
                mainHandler.post(() -> tvStatus.setText("Awaiting 4G/5G..."));
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            } else {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }

            String freshIp = fetchPublicIp();
            for (int ipRetry = 1; ipRetry <= 3; ipRetry++) {
                if (previousIp.isEmpty() || previousIp.equals("...") || previousIp.equals("Unknown") || !freshIp.equals(previousIp)) {
                    break;
                }
                final int retryNum = ipRetry;
                mainHandler.post(() -> tvStatus.setText("Same IP! Re-toggling Airplane (" + retryNum + "/3)..."));
                runRootCommand("cmd connectivity airplane-mode enable || settings put global airplane_mode_on 1");
                runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state true");
                try { Thread.sleep(2500); } catch (InterruptedException ignored) {}
                runRootCommand("cmd connectivity airplane-mode disable || settings put global airplane_mode_on 0");
                runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state false");
                for (int i = 0; i < 40; i++) {
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    if (isInternetAvailable()) break;
                }
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                freshIp = fetchPublicIp();
            }

            previousIp = freshIp;
            final String displayIp = freshIp;

            mainHandler.post(() -> {
                currentIp = displayIp;
                tvIp.setText("IP: " + displayIp);
                tvStatus.setText("Ready");
                setButtonsEnabled(true);
                isRotating = false;
                refreshIpAndLoad(true);
            });
        }).start();
    }

    private boolean isInternetAvailable() {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL("https://connectivitycheck.gstatic.com/generate_204").openConnection();
            conn.setRequestProperty("User-Agent", "Android");
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.connect();
            return conn.getResponseCode() == 204;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean runRootCommand(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(p.getOutputStream());
            os.writeBytes(cmd + "\n");
            os.writeBytes("exit\n");
            os.flush();
            return (p.waitFor() == 0);
        } catch (Exception ignored) {
            return false;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) webView.resumeTimers();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (webView != null) webView.resumeTimers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.resumeTimers();
    }

    @Override
    protected void onDestroy() {
        disarmWatchdog();
        if (isFinishing()) {
            try { stopService(new Intent(this, KeepAliveService.class)); } catch (Exception ignored) {}
        }
        try {
            if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            moveTaskToBack(true);
        }
    }
}
