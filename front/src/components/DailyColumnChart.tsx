import { useState } from 'react'

type Point = { date: string; count: number }

type Props = {
  title: string
  unit: string
  /** 오래된 날부터. 빈 날도 0으로 들어 있어야 한다. */
  points: Point[]
}

/** 세로축 최댓값. 1·2·5 단위 중 최댓값 이상인 가장 작은 수(가운데 눈금 없이 0과 최대만 쓴다). */
function axisMax(maxCount: number): number {
  if (maxCount <= 1) return 1
  const magnitude = 10 ** Math.floor(Math.log10(maxCount))
  const step = [1, 2, 5, 10].find((multiple) => multiple * magnitude >= maxCount) ?? 10
  return step * magnitude
}

/** "2026-12-29" → "12/29" */
function shortDate(date: string): string {
  const [, month, day] = date.split('-')
  return `${Number(month)}/${Number(day)}`
}

/** 일별 막대 그래프 하나. 막대에 올리면 그날 값을, 표 보기로 전체 값을 보여준다. 스타일은 AdminStatsPage.css. */
export default function DailyColumnChart({ title, unit, points }: Props) {
  const [hoveredIndex, setHoveredIndex] = useState<number | null>(null)
  const total = points.reduce((sum, point) => sum + point.count, 0)
  const top = axisMax(Math.max(0, ...points.map((point) => point.count)))
  const hovered = hoveredIndex === null ? undefined : points[hoveredIndex]

  return (
    <div className="stats-card">
      <h3>{title}</h3>
      {/* 막대에 올리면 합계 자리에 그날 값을 보여준다(좁은 화면에서도 잘리지 않는다). */}
      <p className="daily-chart-readout">
        {hovered ? shortDate(hovered.date) : '기간 합계'}{' '}
        <strong>
          {(hovered ? hovered.count : total).toLocaleString()}
          {unit}
        </strong>
      </p>
      <div
        className="daily-chart"
        role="img"
        aria-label={`${title} 일별 추이, 기간 합계 ${total.toLocaleString()}${unit}. 날짜별 값은 아래 표 보기에 있습니다.`}
      >
        <div className="daily-chart-axis">
          <span>{top.toLocaleString()}</span>
          <span>0</span>
        </div>
        <div className="daily-chart-plot" onMouseLeave={() => setHoveredIndex(null)}>
          {points.map((point, index) => (
            <div
              key={point.date}
              className={'daily-chart-slot' + (index === hoveredIndex ? ' hovered' : '')}
              onMouseEnter={() => setHoveredIndex(index)}
              onClick={() => setHoveredIndex(index)}
            >
              {point.count > 0 && <span style={{ height: `${(point.count / top) * 100}%` }} />}
            </div>
          ))}
        </div>
        <div className="daily-chart-dates">
          <span>{shortDate(points[0].date)}</span>
          <span>{shortDate(points[points.length - 1].date)}</span>
        </div>
      </div>
      <details className="daily-chart-table">
        <summary>표로 보기</summary>
        <div>
          <table>
            <thead>
              <tr>
                <th scope="col">날짜</th>
                <th scope="col">{title}</th>
              </tr>
            </thead>
            <tbody>
              {[...points].reverse().map((point) => (
                <tr key={point.date}>
                  <td>{point.date}</td>
                  <td>
                    {point.count.toLocaleString()}
                    {unit}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </details>
    </div>
  )
}
