// NOTE: all data on this page is placeholder/mock data for the design preview.
// Once the Spring Boot backend is ready, these will be replaced with fetch() calls
// to endpoints like /api/dashboard/summary, /api/dashboard/income-trend, etc.

document.addEventListener('DOMContentLoaded', function () {
  const greenMid = '#1F7A4D';
  const mint = '#D3E8DB';
  const amber = '#D97B06';

  const incomeCtx = document.getElementById('incomeChart');
  if (incomeCtx) {
    new Chart(incomeCtx, {
      type: 'line',
      data: {
        labels: ['Juni', 'Julai', 'Agosti', 'Septemba', 'Oktoba', 'Novemba'],
        datasets: [{
          label: 'Mapato (TZS milioni)',
          data: [14.2, 15.1, 13.8, 16.4, 16.7, 18.2],
          borderColor: greenMid,
          backgroundColor: 'rgba(31,122,77,0.08)',
          fill: true,
          tension: 0.35,
          pointRadius: 3,
          pointBackgroundColor: greenMid
        }]
      },
      options: {
        plugins: { legend: { display: false } },
        scales: {
          y: { beginAtZero: false, grid: { color: '#EEF3F0' }, ticks: { font: { size: 11 } } },
          x: { grid: { display: false }, ticks: { font: { size: 11 } } }
        }
      }
    });
  }

  const occCtx = document.getElementById('occupancyChart');
  if (occCtx) {
    new Chart(occCtx, {
      type: 'doughnut',
      data: {
        labels: ['Vilivyopangwa', 'Wazi'],
        datasets: [{
          data: [98, 14],
          backgroundColor: [greenMid, mint],
          borderWidth: 0
        }]
      },
      options: {
        cutout: '68%',
        plugins: { legend: { position: 'bottom', labels: { font: { size: 12 }, boxWidth: 10, padding: 16 } } }
      }
    });
  }
});