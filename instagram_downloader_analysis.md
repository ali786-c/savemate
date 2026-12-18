# SaveMate - Instagram Video Downloader Deep-Dive Report

Yahan **Instagram Downloading Feature** ki mukammal deep-dive report aur technical analysis di gayi hai taaki aap is feature par aasani se kaam kar sakein.

---

## 🗺️ Architectural Workflow (Flow Diagram)

Yeh diagram dikhata hai ke jab user Instagram link paste karta hai to data kis tarah travel karta hai:

```mermaid
sequenceDiagram
    autonumber
    actor User as User Interface (Jetpack Compose)
    participant DM as DownloadManager (Kotlin Object)
    participant ID as InstagramDownloader (PlatformDownloader)
    participant X2 as X2Download API (External)
    participant VS as VideoDownloaderService
    participant AM as Android DownloadManager (OS)
    participant DB as AppDatabase (Room)

    User->>DM: Paste instagram.com/reel/... & click Download
    DM->>ID: canHandleUrl(url) check -> returns true
    DM->>ID: fetchVideoData(url)
    ID->>X2: POST https://x2download.app/api/ajaxSearch (with url & vt=facebook)
    X2-->>ID: Returns JSON {status: "ok", data: "HTML content"}
    ID->>ID: Parse HTML via Regex (Extract Video/Photo URL & Cover)
    ID->>ID: Resolve size via HEAD / Range GET request
    ID->>ID: Decode JWT & efg payload for duration_s
    ID-->>DM: Returns SocialVideoModel
    DM-->>User: Show video info & start download
    User->>VS: downloadVideo()
    VS->>AM: Enqueue download request (SaveMate/FileName.mp4)
    VS->>DB: Add pending entry to DB
    AM-->>User: Download progress in notifications
    AM->>DB: DownloadCompleteReceiver triggered -> Update status to COMPLETED & save to DB
```

---

## 📁 File Structure & Key Files

Instagram Downloading feature niche diye gaye files ke zariye chalta hai:

1. **[InstagramDownloader.kt](file:///c:/Users/Muhammad%20Aliyan/Desktop/New%20folder/app/src/main/java/com/devwithguru/allinonevidedownloder/network/InstagramDownloader.kt)**: Core class jahan API integration, regex parsing aur metadata extraction hoti hai.
2. **[DownloadManager.kt](file:///c:/Users/Muhammad%20Aliyan/Desktop/New%20folder/app/src/main/java/com/devwithguru/allinonevidedownloder/network/DownloadManager.kt)**: Router jo url type ko check kar ke right downloader logic apply karta hai.
3. **[VideoDownloaderService.kt](file:///c:/Users/Muhammad%20Aliyan/Desktop/New%20folder/app/src/main/java/com/devwithguru/allinonevidedownloder/network/VideoDownloaderService.kt)**: Jo Android system ke `DownloadManager` API ka use kar ke background threads par actual file download karta hai.
4. **[DownloadCompleteReceiver.kt](file:///c:/Users/Muhammad%20Aliyan/Desktop/New%20folder/app/src/main/java/com/devwithguru/allinonevidedownloder/network/DownloadCompleteReceiver.kt)**: BroadcastReceiver jo download complete/fail hone par notifications handle karta hai aur status database mein update karta hai.

---

## 🔍 Technical Deep-Dive: How it Works

### 1. Link Detection & Dispatching
Jab user home screen par koi link enter karta hai to `DownloadManager.kt` use analyze karta hai:
```kotlin
override fun canHandleUrl(url: String): Boolean {
    return url.contains("instagram.com", ignoreCase = true) || 
           url.contains("instagr.am", ignoreCase = true)
}
```
Agar domain matched hai to controller execution control `InstagramDownloader` ko hand-over kar deta hai.

---

### 2. Third-Party API Request (`x2download.app`)
Instagram directly anonymous media links generate karne se block karta hai, is liye yeh app **X2Download API** ka proxy endpoint use karti hai:
- **API URL**: `https://x2download.app/api/ajaxSearch`
- **Method**: `POST`
- **Request Parameters**:
  - `q`: `<User-entered Instagram Link>`
  - `vt`: `"facebook"` (Note: API parameters target Facebook, but it resolves Instagram URLs too)
- **Headers**: Custom `User-Agent` headers user ki authenticity identify karne ke liye add kiye gaye hain taaki cloudflare blocking se bacha ja sake.

---

### 3. Parsing HTML Data (Extraction Layer)
API response raw JSON format mein hota hai jismein HTML data embedded hota hai:
```json
{
  "status": "ok",
  "data": "<div class=\"thumbnail\">... <a href=\"https://instagram.fdel1-3.fna.fbcdn.net/...\" title=\"Download Video\">...</div>"
}
```
`InstagramDownloader` is HTML block mein se regex standard patterns ka use kar ke teen major inputs extract karta hai:

#### A. Thumbnail / Cover Image:
```kotlin
val imgPattern = Pattern.compile("<img[^>]+src=\"([^\"]+)\"")
```
Yeh pattern image tag ka source extract karta hai jo video load hone tak preview image ke tor par use hota hai.

#### B. Video Direct Links:
```kotlin
val vidPattern = Pattern.compile("<a[^>]+href=\"([^\"]+)\"[^>]*title=\"Download Video\"")
```
Yeh direct high-quality video links extract karne ke liye anchors check karta hai jo click par download ho sakein.

#### C. Photo Direct Links (Fallback):
Agar user ne video ki jagah image post link provide kiya hai, to download link fail ho jata hai. Aise case mein fallback logic activate hota hai:
```kotlin
val photoPattern = Pattern.compile("<a[^>]+href=\"([^\"]+)\"[^>]*title=\"Download Photo\"")
```

---

### 4. File Size Resolution (`getFileSize`)
Video metadata populate karne ke liye accurate file size zaroori hai. Iske liye do methods use hote hain:
* **Primary (HEAD Request)**: Direct file headers fetch karne ki koshish ki jati hai taaki direct file fetch kiye bina size check ho jaye (`Content-Length` header check kiya jata hai).
* **Fallback (Range GET Request)**: Kuch cases mein CDN block direct HEAD request reject karta hai. Us case mein app short range requests use karti hai headers pull karne ke liye:
  ```kotlin
  val rangeRequest = Request.Builder()
      .url(url)
      .header("Range", "bytes=0-0")
      .build()
  ```
  Response ke header `Content-Range: bytes 0-0/1605195` se total size `1605195` (1.6 MB) parse kiya jata hai.

---

### 5. Media Duration Extra Parsing
Kuch URLs ke andar video ke token parameters nested hote hain. `InstagramDownloader` in JWT (JSON Web Token) parameters ko parse aur base64 decode kar ke duration extract karta hai:
1. Token split character `.` ke base par split hota hai aur payload decode hota hai.
2. Us payload ke andar se key `"url"` aur us url se secondary parameter `efg` fetch kiya jata hai.
3. `efg` key Base64 decode ho kar metadata JSON return karti hai jismein se `"duration_s"` read kar liya jata hai.

---

## ⚠️ Potential Failure Points & Risks

Agar aap is feature par future work karna chahte hain to in items ko dhyan mein rakhein:

> [!WARNING]
> **API Dependency Risk**
> Yeh downloading pipeline direct scrape nahi karti balki `x2download.app` website par dependent hai. Agar X2Download ne apni API request security (e.g. CSRF tokens, Captcha verification) enhance ki ya endpoint band kiya, to Instagram downloads foran break ho jayenge.

> [!WARNING]
> **Fragile Regex Engine**
> HTML response string ko regex ke zariye match kiya ja raha hai. Agar website ka response format zara sa bhi change hua (jaise double quotes ki jagah single quotes use ho gaye ya attributes ki sequence change hui), to compile pattern match fail ho jayega aur custom exception throw hogi.

> [!NOTE]
> **No Secondary Fallbacks**
> Facebook aur TikTok ki tarah yahan koi backup server ya local API handler configured nahi hai. Pure setup ka control akele single third-party request path par dependent hai.

---

## 💡 Recommendations for Future Improvements (Aapke Kaam Ke Liye)

Agar aap is code/feature ko rewrite ya expand kar rahe hain to in features ko zaroori consider karein:

1. **Implement JSoup Parser**: Regex code readability aur parsing stability ko enhance karne ke liye regex patterns ki jagah robust HTML parser library [JSoup](https://jsoup.org/) use karein:
   ```kotlin
   val document = Jsoup.parse(html)
   val downloadBtn = document.select("a[title*=Download]").first()
   val downloadUrl = downloadBtn?.attr("href")
   ```
2. **Add Backup Proxy API**: Apne guides (`fbguide.txt` / `instaguide.txt`) mein shared autolink APIs (`https://api.zm.io.vn/v1/social/autolink`) ko Instagram fallback paths ke tor par configure karein taaki redundant systems active rahein.
3. **Advanced Carousel/Multi-Post Support**: Aajkal Instagram par multi-slide (Carousels) reels aur image bundles aate hain. Current logic sirf index `0` (pehle file) ko fetch karta hai. Model ko update kar ke links ki poori List handle karne ki support add ki ja sakti hai.
