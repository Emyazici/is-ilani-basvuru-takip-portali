import { useParams } from 'react-router-dom'
import { publicJobUrl } from '../publicPages'

// Thymeleaf ilan detayındaki "Başvur" bağlantısı buraya gelir. Girişsiz kullanıcıyı
// ProtectedRoute giriş sayfasına gönderir, girişten sonra buraya geri döner.
// Başvuru formu Aşama 8'de eklenecek.
export default function ApplyPage() {
  const { id } = useParams()

  return (
    <>
      <h1 className="h3 mb-3">İlana başvur</h1>
      <div className="alert alert-info">Başvuru formu hazırlanıyor.</div>
      <a href={publicJobUrl(id)}>İlana dön</a>
    </>
  )
}
