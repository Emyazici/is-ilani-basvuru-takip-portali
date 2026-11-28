import { PUBLIC_JOBS_URL } from '../publicPages'

export default function HomePage() {
  return (
    <>
      <h1>İş İlanı ve Başvuru Takip Portalı</h1>
      <p className="lead">Adaylar ilanlara başvurur, işverenler başvuruları takip eder.</p>
      <a className="btn btn-primary" href={PUBLIC_JOBS_URL}>
        İlanlara göz at
      </a>
    </>
  )
}
