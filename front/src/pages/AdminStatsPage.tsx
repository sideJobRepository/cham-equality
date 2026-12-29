import { useCallback, useState } from 'react'
import { downloadUserStatsExcel, fetchUserStats, type LabelCount } from '@/api/adminApi'
import DailyColumnChart from '@/components/DailyColumnChart'
import { useAdminRequest } from '@/hooks/useAdminRequest'
import { useFeedback } from '@/hooks/useFeedback'
import { useUrlFilter } from '@/hooks/useListQuery'
import { usePagedList } from '@/hooks/usePagedList'
import { saveBlob } from '@/lib/file/download'
import './AdminReportsPage.css'
import './AdminStatsPage.css'

const PERIODS = ['7', '30', '90'] as const

const PLATFORM_LABEL: Record<string, string> = {
  ANDROID: '안드로이드',
  IOS: 'iOS',
}

const LANGUAGE_LABEL: Record<string, string> = {
  KO: '한국어',
  EN: '영어',
  ZH: '중국어',
  JA: '일본어',
  VI: '베트남어',
}

/**
 * 앱 이용자 통계. 기기 수는 앱이 켜질 때 서버에 등록하는 푸시 토큰 기준이다.
 * 스토어의 누적 다운로드 수와는 다르다(앱을 지운 기기는 알림 발송 때 정리되고, 재설치하면 새 기기로 센다).
 */
export default function AdminStatsPage() {
  const { filter: period, setFilter: setPeriod } = useUrlFilter(PERIODS, '30')
  const fetchStats = useCallback(() => fetchUserStats(Number(period)), [period])
  const { data, loading, error, reload } = usePagedList(fetchStats, '통계를 불러오지 못했습니다')
  const { run } = useAdminRequest()
  const { toast } = useFeedback()
  const [downloading, setDownloading] = useState(false)

  const handleDownload = async () => {
    setDownloading(true)
    const result = await run(downloadUserStatsExcel(Number(period)), '엑셀을 내려받지 못했습니다')
    setDownloading(false)
    if (!result.ok) {
      if (result.message) toast(result.message, 'error')
      return
    }
    // 서버가 채운 마지막 날짜(오늘, 한국 시간)를 파일 이름에 쓴다.
    saveBlob(result.data, `이용자통계_최근${period}일_${data?.daily.at(-1)?.date ?? ''}.xlsx`)
  }

  return (
    <div className="admin-reports-page admin-stats-page">
      <header className="admin-header">
        <div>
          <h1>이용자 통계</h1>
          <p className="subtitle">앱을 설치하고 사용하는 기기와 회원 수를 봅니다</p>
        </div>
        <div className="stats-actions">
          <button
            type="button"
            className="stats-refresh"
            onClick={handleDownload}
            disabled={downloading || !data}
          >
            {downloading ? '내려받는 중…' : '엑셀 다운로드'}
          </button>
          <button type="button" className="stats-refresh" onClick={reload} disabled={loading}>
            {loading ? '불러오는 중…' : '새로고침'}
          </button>
        </div>
      </header>

      {error && (
        <div className="stats-error" role="alert">
          {error}
        </div>
      )}
      {!data && loading && <div className="state">불러오는 중…</div>}

      {data && (
        <div className="stats-body" aria-busy={loading}>
          <div className="stats-tiles">
            <StatTile label="오늘 접속" value={data.activeToday} unit="대" />
            <StatTile label="최근 7일 접속" value={data.active7Days} unit="대" />
            <StatTile label="최근 30일 접속" value={data.active30Days} unit="대" />
            <StatTile label="기기(중복 제외)" value={data.totalDevices} unit="대" />
            <StatTile label="회원" value={data.totalMembers} unit="명" />
          </div>

          <section>
            <h2 className="stats-section-title">일별 추이</h2>
            <div className="filter-bar" role="group" aria-label="기간">
              {PERIODS.map((periodOption) => (
                <button
                  key={periodOption}
                  type="button"
                  className={periodOption === period ? 'active' : ''}
                  aria-pressed={periodOption === period}
                  onClick={() => setPeriod(periodOption)}
                >
                  최근 {periodOption}일
                </button>
              ))}
            </div>
            <div className="stats-grid">
              <DailyColumnChart
                title="다운로드 수"
                unit="대"
                points={data.daily.map((day) => ({ date: day.date, count: day.newDevices }))}
              />
              <DailyColumnChart
                title="새 회원"
                unit="명"
                points={data.daily.map((day) => ({ date: day.date, count: day.newMembers }))}
              />
            </div>
          </section>

          <section>
            <h2 className="stats-section-title">등록된 기기 구성</h2>
            <div className="stats-grid">
              <Breakdown title="플랫폼" items={data.platforms} labels={PLATFORM_LABEL} />
              <Breakdown title="앱 언어" items={data.languages} labels={LANGUAGE_LABEL} />
            </div>
          </section>
        </div>
      )}
    </div>
  )
}

function StatTile({ label, value, unit }: { label: string; value: number; unit: string }) {
  return (
    <div className="stats-tile">
      <span className="stats-tile-label">{label}</span>
      <span className="stats-tile-value">
        {value.toLocaleString()}
        <span className="stats-tile-unit">{unit}</span>
      </span>
    </div>
  )
}

type BreakdownProps = {
  title: string
  items: LabelCount[]
  labels: Record<string, string>
}

function Breakdown({ title, items, labels }: BreakdownProps) {
  const total = items.reduce((sum, item) => sum + item.count, 0)
  return (
    <div className="stats-card">
      <h3>{title}</h3>
      {items.length === 0 && <p className="stats-empty">아직 등록된 기기가 없습니다.</p>}
      <ul className="stats-breakdown">
        {items.map((item) => (
          <li key={item.key}>
            <span>{labels[item.key] ?? item.key}</span>
            <span className="stats-breakdown-track" aria-hidden="true">
              <span style={{ width: `${(item.count / total) * 100}%` }} />
            </span>
            <span className="stats-breakdown-count">
              {item.count.toLocaleString()}대 ({Math.round((item.count / total) * 100)}%)
            </span>
          </li>
        ))}
      </ul>
    </div>
  )
}
