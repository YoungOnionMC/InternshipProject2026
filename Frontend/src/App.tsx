import { useEffect, useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import heroImg from './assets/hero.png'
import './App.css'
import { PortsPieChart } from './PortsPieChart.tsx'
import { SpecificPortInfo } from './SpecificPortInfo.tsx'



function App() {
  const [count, setCount] = useState(0)
  const [selectedPortId, setSelectedPortId] = useState<string | null>(null);

  return (
    <>
        <PortsPieChart setSelectedPortId={setSelectedPortId} />
        <SpecificPortInfo portID={selectedPortId}/>
    </>
  )
}

export default App
