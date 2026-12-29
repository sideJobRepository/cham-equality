import { useCallback, useEffect, useState } from 'react'
import { downloadFilesAsZip, fetchShelterPhotos } from '@/api/adminApi'
import { useAdminRequest } from '@/hooks/useAdminRequest'
import { useFeedback } from '@/hooks/useFeedback'
import { usePagedList } from '@/hooks/usePagedList'
import { saveBlob } from '@/lib/file'
import { SHELTER_IMAGE_CATEGORY_LABEL } from '@/lib/shelterImageCategory'
import type { Shelter } from '@/types/shelter'
import './AdminReportDetailModal.css'

type Props = {
  shelter: Shelter
  onClose: () => void
}

export default function AdminShelterPhotosModal({ shelter, onClose }: Props) {
  const { run } = useAdminRequest()
  const { toast } = useFeedback()
  const shelterId = shelter.id
  const fetchPhotos = useCallback(() => fetchShelterPhotos(shelterId), [shelterId])
  const { data: photos, loading, error } = usePagedList(fetchPhotos, '사진을 불러오지 못했습니다')
  const [zipping, setZipping] = useState(false)

  useEffect(() => {
    const handleKeyDown = (keyboardEvent: KeyboardEvent) => {
      if (keyboardEvent.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', handleKeyDown)
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', handleKeyDown)
      document.body.style.overflow = ''
    }
  }, [onClose])

  const handleDownloadAll = async () => {
    if (!photos || photos.length === 0) return
    const zipName = `shelter-${shelterId}-photos.zip`
    setZipping(true)
    const result = await run(
      downloadFilesAsZip(photos.map((photo) => photo.fileId), zipName),
      '일괄 다운로드 실패',
    )
    setZipping(false)
    if (result.ok) saveBlob(result.data, zipName)
    else if (result.message) toast(result.message, 'error')
  }

  return (
    <div className="detail-backdrop" onClick={onClose}>
      <div className="detail-modal" onClick={(clickEvent) => clickEvent.stopPropagation()}>
        <header className="detail-header">
          <div className="detail-title">
            <h2>{shelter.name || '이름 없는 대피소'}</h2>
            <p className="detail-sub">
              대피소 #{shelterId}
              {shelter.address && ` · ${shelter.address}`}
            </p>
          </div>
          <div className="detail-header-actions">
            <button type="button" className="detail-close" aria-label="닫기" onClick={onClose}>✕</button>
          </div>
        </header>

        <div className="detail-body">
          {loading && <div className="state">불러오는 중…</div>}
          {error && <div className="state error">{error}</div>}

          {photos && !loading && !error && (
            <section className="images-section">
              <div className="images-header">
                <h3>등록된 사진 ({photos.length}장)</h3>
                {photos.length > 0 && (
                  <button type="button" className="zip-btn" onClick={handleDownloadAll} disabled={zipping}>
                    {zipping ? '다운로드 중…' : '전체 다운로드'}
                  </button>
                )}
              </div>
              <div className="images-grid">
                {photos.map((photo) => (
                  <figure key={photo.fileId} className="image-card">
                    <a href={photo.url} target="_blank" rel="noopener noreferrer">
                      <img src={photo.url} alt={photo.description || photo.fileName} />
                    </a>
                    <figcaption>
                      {photo.category && (
                        <span className="cat-tag">
                          {SHELTER_IMAGE_CATEGORY_LABEL[photo.category] ?? photo.category}
                        </span>
                      )}
                      {photo.description && <span className="desc">{photo.description}</span>}
                    </figcaption>
                  </figure>
                ))}
              </div>
            </section>
          )}
        </div>
      </div>
    </div>
  )
}
