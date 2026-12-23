# TudyNightvision

Oyunculara tek komutla sınırsız gece görüşü veren, durumu SQLite üzerinde kalıcı saklayan hafif eklenti.

## Öne Çıkan Özellikler

- `/nv` ile anında sınırsız gece görüşü açma ve kapatma
- Oyundan çıkıp girince veya ölünce tercihin SQLite'tan otomatik geri yüklenmesi
- TudySettings Oynanış menüsü ile tam entegrasyon
- Esnek `messages.yml` (CHAT / ACTIONBAR / TITLE) desteği

## Komutlar

| Komut | Türkçe Alias | Açıklama |
| :--- | :--- | :--- |
| `/nv` | `/gecegorusu, /nightvision` | Sınırsız gece görüşünü açar veya kapatır |
| `/tudynv reload` | `—` | Yapılandırma ve mesaj dosyalarını yeniler |

## Yetkiler (Permissions)

| Yetki | Varsayılan | Açıklama |
| :--- | :---: | :--- |
| `tudynv.admin` | `op` | Eklenti yapılandırmasını yenileme yetkisi |

## Kurulum

### Gereksinimler
- Paper 26.4.1+ & Java 25

### Adımlar
1. En güncel `TudyNightvision-1.0.jar` dosyasını [Releases](https://github.com/TudyProjects/TudyNightvision/releases/latest) sayfasından indirin.
2. İndirdiğiniz `.jar` dosyasını sunucunuzun `plugins/` klasörüne atın.
3. Sunucuyu başlatın; `plugins/TudyNightvision/` altında yapılandırma ve veri dosyaları otomatik oluşturulur.
4. `config.yml` üzerinden ayarları ve isteğe bağlı `auto-update: true` otomatik güncelleme seçeneğini düzenleyin.

---
**Geliştirici:** `tudy314` · **Seri:** [TudyProjects](https://github.com/TudyProjects)
