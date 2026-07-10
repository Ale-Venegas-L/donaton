import { Routes, Route } from 'react-router'
import Donations from './pages/Donations'
import Home from './pages/Home'
import Campaigns from './pages/Campaigns'
import Volunteers from './pages/Volunteers'
import Login from './pages/Login'
import Register from './pages/Register'
import Navbar from './components/organisms/Navbar'
import NotFound from './components/atoms/NotFound'
import { ProtectedRoute, ProtectedRouteByRole, GuestRoute } from './components/templates/ProtectedRoute'

function App() {
  return (
    <>
      <Navbar />
      <main>
        <Routes>
          <Route path="/login" element={<GuestRoute><Login /></GuestRoute>} />
          <Route path="/register" element={<GuestRoute><Register /></GuestRoute>} />
          <Route path="/" element={
            <ProtectedRoute>
              <Home />
            </ProtectedRoute>
          } />
          <Route path="/campaigns" element={
            <ProtectedRoute>
              <Campaigns />
            </ProtectedRoute>
          } />
          <Route path="/donations" element={
            <ProtectedRoute>
              <Donations />
            </ProtectedRoute>
          } />
          <Route path="/volunteers" element={
            <ProtectedRouteByRole requiredRole="admin">
              <Volunteers />
            </ProtectedRouteByRole>
          } />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
    </>
  )
}

export default App
