import { useCallback, useState } from 'react'
import { fetchSheltersWithPhotos, type ShelterPhotoSummary } from '@/api/adminApi'
import AdminShelterPhotosModal from '@/components/AdminShelterPhotosModal'
import Pagination from '@/components/common/Pagination'
import { useUrlPage, useUrlSearch } from '@/hooks/useListQuery'
import { usePagedList } from '@/hooks/usePagedList'
import { SHELTER_TYPE_LABEL } from '@/types/shelter'
import './AdminReportsPage.css'
import './AdminShelterPhotosPage.css'

const PAGE_SIZE = 20

export default function AdminShelterPhotosPage() {
  const { keywordInput, setKeywordInput, query } = useUrlSearch()
  const { page, setPage } = useUrlPage()
  const [selected, setSelected] = useState<ShelterPhotoSummary | null>(null)

  const fetchPage = useCallback(() => fetchSheltersWithPhotos(query, page, PAGE_SIZE), [query, page])
  const { data, loading, error } = usePagedList(fetchPage)
  const closeModal = useCallback(() => setSelected(null), [])

  return (
    <div className="admin-reports-page admin-shelter-photos-page">
      <header className="admin-header">
        <div>
          <h1>사진 등록 대피소</h1>
          <p className="subtitle">총 {data?.totalElements ?? 0}곳 · 승인되어 앱에 보이는 사진 기준</p>
        </div>
      </header>

      <div className="search-bar">
        <input
          value={keywordInput}
          onChange={(changeEvent) => setKeywordInput(changeEvent.target.value)}
          placeholder="시설명, 도로명, 구주소로 검색"
        />
        {keywordInput && (
          <button type="button" className="search-clear" aria-label="검색어 지우기" onClick={() => setKeywordInput('')}>✕</button>
        )}
      </div>

      {loading && !data && <div className="state">불러오는 중…</div>}
      {error && <div className="state error">{error}</div>}

      {data && !error && (
        <>
          <div className="reports-table-wrap" aria-busy={loading}>
            <table className="reports-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>시설명</th>
                  <th>타입</th>
                  <th>주소</th>
                  <th>사진</th>
                  <th>최근 등록</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {data.content.map((shelter) => (
                  <tr key={shelter.shelterId}>
                    <td>{shelter.shelterId}</td>
                    <td>{shelter.name ?? '이름 없음'}</td>
                    <td>{shelter.shelterType ? SHELTER_TYPE_LABEL[shelter.shelterType] : '-'}</td>
                    <td>{shelter.address ?? '-'}</td>
                    <td className="num">{shelter.photoCount}장</td>
                    <td className="date">{shelter.lastPhotoDate?.slice(0, 10) ?? '-'}</td>
                    <td className="center">
                      <button type="button" className="view-btn" onClick={() => setSelected(shelter)}>
                        사진 보기
                      </button>
                    </td>
                  </tr>
                ))}
                {data.empty && (
                  <tr>
                    <td colSpan={7} className="center">
                      {query ? '검색 결과가 없습니다' : '사진이 등록된 대피소가 없습니다'}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <Pagination page={page} totalPages={data.totalPages} onChange={setPage} />
        </>
      )}

      {selected && <AdminShelterPhotosModal shelter={selected} onClose={closeModal} />}
    </div>
  )
}
