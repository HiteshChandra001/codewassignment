import { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import 'bootstrap/dist/css/bootstrap.min.css'

const usd = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' })

function App() {
  const [text, setText] = useState('')
  const [query, setQuery] = useState({ q: '', category: '', page: 0 })
  const [state, setState] = useState({ loading: true })

  useEffect(() => {
    const timer = setTimeout(
      () => setQuery(old => (old.q === text ? old : { ...old, q: text, page: 0 })), 300)
    return () => clearTimeout(timer)
  }, [text])

  useEffect(() => {
    const controller = new AbortController()
    setState({ loading: true })
    fetch('/api/products/search?' + new URLSearchParams(query), { signal: controller.signal })
      .then(async response => {
        if (!response.ok) {
          const body = await response.json().catch(() => ({}))
          throw new Error(body.message || `Request failed (${response.status})`)
        }
        return response.json()
      })
      .then(data => { if (!controller.signal.aborted) setState({ data }) })
      .catch(e => { if (!controller.signal.aborted) setState({ error: e.message }) })
    return () => controller.abort()
  }, [query])

  const { loading, error, data } = state
  const goTo = page => setQuery({ ...query, page })

  return (
    <main className="container py-4" style={{ maxWidth: 760 }}>
      <h1 className="h3 mb-3">Product search</h1>
      <div className="row g-3 mb-3">
        <div className="col-sm-8">
          <label htmlFor="q" className="form-label">Name starts with</label>
          <input id="q" className="form-control" value={text} maxLength={80}
                 onChange={e => setText(e.target.value)} />
        </div>
        <div className="col-sm-4">
          <label htmlFor="category" className="form-label">Category</label>
          <select id="category" className="form-select" value={query.category}
                  onChange={e => setQuery({ q: text, category: e.target.value, page: 0 })}>
            <option value="">All categories</option>
            <option value="TOOLS">Tools</option>
            <option value="OFFICE">Office</option>
            <option value="ELECTRONICS">Electronics</option>
          </select>
        </div>
      </div>

      {loading && <p role="status">Searching…</p>}
      {error && <div role="alert" className="alert alert-danger">{error}</div>}
      {data && <>
        <p role="status">{data.total.toLocaleString('en-US')} products</p>
        {data.total === 0 ? <p>No products match. Try a shorter name or another category.</p> : (
          <div className="table-responsive">
            <table className="table">
              <thead><tr><th>Name</th><th>Category</th><th className="text-end">Price</th></tr></thead>
              <tbody>
                {data.items.map(item => (
                  <tr key={item.id}>
                    <td>{item.name}</td><td>{item.category}</td>
                    <td className="text-end">{usd.format(item.priceCents / 100)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {data.totalPages > 0 && (
          <nav aria-label="Pagination" className="d-flex gap-3 align-items-center">
            <button className="btn btn-outline-primary" disabled={data.page === 0}
                    onClick={() => goTo(data.page - 1)}>Previous</button>
            <span>Page {data.page + 1} of {data.totalPages}</span>
            <button className="btn btn-outline-primary"
                    disabled={data.page + 1 >= data.totalPages || data.page >= 1000}
                    onClick={() => goTo(data.page + 1)}>Next</button>
          </nav>
        )}
      </>}
    </main>
  )
}

createRoot(document.getElementById('root')).render(<App />)
