<template>
  <div class="game-container">
    <div class="game-header">
      <h1>🚀 火箭着陆游戏</h1>
      <div class="player-info">
        <input 
          v-model="playerName" 
          type="text" 
          placeholder="输入你的名字"
          @blur="updatePlayerName"
          class="name-input"
        />
      </div>
    </div>

    <div class="game-layout">
      <div class="left-panel">
        <div class="game-canvas-container">
          <canvas ref="rocketCanvas" :width="400" :height="600"></canvas>
          <div v-if="gameState.gameOver" class="game-over-overlay">
            <div class="game-over-content">
              <h2 v-if="gameState.landed" class="success-text">🎉 成功着陆！</h2>
              <h2 v-else class="fail-text">💥 坠毁！</h2>
              <p v-if="gameState.landed">着陆速度: {{ Math.abs(gameState.velocity).toFixed(2) }} m/s</p>
              <p v-if="gameState.landed">剩余燃料: {{ gameState.fuel.toFixed(1) }} kg</p>
              <p v-if="gameState.landed" class="score-text">得分: {{ gameState.score }}</p>
              <p v-else>接地速度: {{ Math.abs(gameState.velocity).toFixed(2) }} m/s</p>
              <p class="hint" v-if="!gameState.landed">速度必须≤3m/s才能安全着陆</p>
              <button @click="restartGame" class="restart-btn">重新开始</button>
            </div>
          </div>
        </div>

        <div class="controls-panel">
          <div class="control-group">
            <label>推力控制 (空格键开火，W/S调节)</label>
            <input 
              type="range" 
              min="0" 
              max="100" 
              v-model="thrustInput"
              @input="onThrustChange"
              class="thrust-slider"
            />
            <div class="thrust-value">{{ thrustInput.toFixed(0) }}%</div>
          </div>

          <div class="quick-controls">
            <button @click="setThrust(0)" class="thrust-btn zero">0%</button>
            <button @click="setThrust(25)" class="thrust-btn low">25%</button>
            <button @click="setThrust(50)" class="thrust-btn med">50%</button>
            <button @click="setThrust(75)" class="thrust-btn high">75%</button>
            <button @click="setThrust(100)" class="thrust-btn full">100%</button>
          </div>
        </div>
      </div>

      <div class="right-panel">
        <div class="instruments-panel">
          <h3>📊 飞行仪表</h3>
          <div class="instrument-grid">
            <div class="instrument">
              <div class="inst-label">高度</div>
              <div class="inst-value" :class="{ 'warning': gameState.altitude < 100 }">
                {{ gameState.altitude.toFixed(1) }} m
              </div>
            </div>
            <div class="instrument">
              <div class="inst-label">速度</div>
              <div class="inst-value" :class="{ 'danger': gameState.velocity > 5, 'warning': gameState.velocity > 3 }">
                {{ Math.abs(gameState.velocity).toFixed(2) }} m/s {{ gameState.velocity < 0 ? '↑' : '↓' }}
              </div>
              <div class="inst-hint" v-if="gameState.velocity > 3">速度过快！</div>
            </div>
            <div class="instrument">
              <div class="inst-label">燃料</div>
              <div class="fuel-bar-container">
                <div class="fuel-bar" :style="{ width: (gameState.fuel / 200 * 100) + '%' }"></div>
              </div>
              <div class="inst-value">{{ gameState.fuel.toFixed(1) }} kg</div>
            </div>
            <div class="instrument">
              <div class="inst-label">推力</div>
              <div class="thrust-display" :class="{ 'active': gameState.thrust > 0 }">
                {{ gameState.thrust.toFixed(0) }}%
              </div>
            </div>
          </div>
        </div>

        <div class="charts-panel">
          <h3>📈 飞行数据</h3>
          <canvas ref="chartCanvas" :width="380" :height="200"></canvas>
        </div>

        <div class="physics-panel">
          <h3>⚛️ 物理公式 (实时计算)</h3>
          
          <div class="physics-section">
            <div class="section-header" @click="togglePhysicsSection('basic')">
              <span>📐 基础常量</span>
              <span class="toggle-icon">{{ physicsSections.basic ? '▼' : '▶' }}</span>
            </div>
            <div v-show="physicsSections.basic" class="section-content">
              <div class="formula-item">
                <div class="formula">m = {{ gameState.rocketMass?.toFixed(0) || 1000 }} kg</div>
                <div class="formula-desc">火箭质量 (固定值)</div>
              </div>
              <div class="formula-item">
                <div class="formula">g = {{ gameState.gravityAcceleration?.toFixed(2) || 1.62 }} m/s²</div>
                <div class="formula-desc">月球重力加速度</div>
              </div>
              <div class="formula-item">
                <div class="formula">a<span class="sub">t_max</span> = {{ gameState.maxThrustAcceleration?.toFixed(1) || 5.0 }} m/s²</div>
                <div class="formula-desc">最大推力加速度 (100%推力)</div>
              </div>
            </div>
          </div>

          <div class="physics-section">
            <div class="section-header" @click="togglePhysicsSection('forces')">
              <span>💪 受力分析</span>
              <span class="toggle-icon">{{ physicsSections.forces ? '▼' : '▶' }}</span>
            </div>
            <div v-show="physicsSections.forces" class="section-content">
              <div class="formula-note">
                坐标系: 向下为正方向 ↓
              </div>
              
              <div class="formula-item highlight">
                <div class="formula">
                  F<span class="sub">g</span> = m × g
                </div>
                <div class="formula-calc">
                  = {{ (gameState.rocketMass || 1000).toFixed(0) }} × {{ (gameState.gravityAcceleration || 1.62).toFixed(2) }}
                </div>
                <div class="formula-result">
                  = <strong>{{ (gameState.gravityForce || 1620).toFixed(1) }} N</strong>
                </div>
                <div class="formula-desc">重力 (恒定)</div>
              </div>

              <div class="formula-item" :class="{ 'active': (gameState.thrust || 0) > 0 }">
                <div class="formula">
                  F<span class="sub">t</span> = m × a<span class="sub">t</span>
                </div>
                <div class="formula-calc">
                  = {{ (gameState.rocketMass || 1000).toFixed(0) }} × {{ (gameState.thrustAcceleration || 0).toFixed(2) }}
                </div>
                <div class="formula-result">
                  = <strong>{{ (gameState.thrustForce || 0).toFixed(1) }} N</strong>
                </div>
                <div class="formula-desc">
                  推力 ({{ (gameState.thrust || 0).toFixed(0) }}%)
                  <span v-if="(gameState.fuel || 0) <= 0" class="warning"> ⚠️ 燃料耗尽</span>
                </div>
              </div>

              <div class="formula-divider"></div>

              <div class="formula-item important">
                <div class="formula">
                  F<span class="sub">net</span> = F<span class="sub">g</span> - F<span class="sub">t</span>
                </div>
                <div class="formula-calc">
                  = {{ (gameState.gravityForce || 1620).toFixed(1) }} - {{ (gameState.thrustForce || 0).toFixed(1) }}
                </div>
                <div class="formula-result">
                  = <strong>{{ (gameState.netForce || 1620).toFixed(1) }} N</strong>
                </div>
                <div class="formula-desc">
                  净力 
                  <span v-if="(gameState.netForce || 1620) > 0" class="direction">↓ 向下加速</span>
                  <span v-else-if="(gameState.netForce || 1620) < 0" class="direction">↑ 向上加速</span>
                  <span v-else class="direction">平衡</span>
                </div>
              </div>
            </div>
          </div>

          <div class="physics-section">
            <div class="section-header" @click="togglePhysicsSection('kinematics')">
              <span>🚀 运动学公式</span>
              <span class="toggle-icon">{{ physicsSections.kinematics ? '▼' : '▶' }}</span>
            </div>
            <div v-show="physicsSections.kinematics" class="section-content">
              <div class="formula-item important">
                <div class="formula">
                  a<span class="sub">net</span> = F<span class="sub">net</span> / m = g - a<span class="sub">t</span>
                </div>
                <div class="formula-calc">
                  = {{ (gameState.gravityAcceleration || 1.62).toFixed(2) }} - {{ (gameState.thrustAcceleration || 0).toFixed(2) }}
                </div>
                <div class="formula-result">
                  = <strong>{{ (gameState.netAcceleration || 1.62).toFixed(3) }} m/s²</strong>
                </div>
                <div class="formula-desc">净加速度 (每秒速度变化量)</div>
              </div>

              <div class="formula-item">
                <div class="formula">
                  v<span class="sub">new</span> = v<span class="sub">prev</span> + a<span class="sub">net</span> × Δt
                </div>
                <div class="formula-calc">
                  每帧更新 (Δt = 1/30 ≈ 0.033s)
                </div>
                <div class="formula-result">
                  当前速度: <strong>{{ Math.abs(gameState.velocity || 0).toFixed(2) }} m/s</strong>
                  {{ (gameState.velocity || 0) < 0 ? '↑' : '↓' }}
                </div>
              </div>

              <div class="formula-item">
                <div class="formula">
                  h<span class="sub">new</span> = h<span class="sub">prev</span> - v × Δt
                </div>
                <div class="formula-desc">位置更新 (v>0时高度减小)</div>
                <div class="formula-result">
                  当前高度: <strong>{{ (gameState.altitude || 500).toFixed(1) }} m</strong>
                </div>
              </div>

              <div class="formula-note warning-note">
                ⚠️ 着陆要求: |v| ≤ 3.0 m/s 才能安全着陆
              </div>
            </div>
          </div>

          <div class="physics-section">
            <div class="section-header" @click="togglePhysicsSection('energy')">
              <span>⚡ 动量与能量</span>
              <span class="toggle-icon">{{ physicsSections.energy ? '▼' : '▶' }}</span>
            </div>
            <div v-show="physicsSections.energy" class="section-content">
              <div class="formula-item">
                <div class="formula">p = m × v</div>
                <div class="formula-result">
                  = <strong>{{ Math.abs(gameState.momentum || 0).toFixed(1) }} kg·m/s</strong>
                </div>
                <div class="formula-desc">动量</div>
              </div>

              <div class="formula-item">
                <div class="formula">E<span class="sub">p</span> = m × g × h</div>
                <div class="formula-calc">
                  = {{ (gameState.rocketMass || 1000).toFixed(0) }} × {{ (gameState.gravityAcceleration || 1.62).toFixed(2) }} × {{ (gameState.altitude || 500).toFixed(1) }}
                </div>
                <div class="formula-result">
                  = <strong>{{ formatEnergy(gameState.potentialEnergy) }}</strong>
                </div>
                <div class="formula-desc">重力势能</div>
              </div>

              <div class="formula-item">
                <div class="formula">E<span class="sub">k</span> = ½ × m × v²</div>
                <div class="formula-result">
                  = <strong>{{ formatEnergy(gameState.kineticEnergy) }}</strong>
                </div>
                <div class="formula-desc">动能</div>
              </div>

              <div class="formula-divider"></div>

              <div class="formula-item highlight">
                <div class="formula">E<span class="sub">total</span> = E<span class="sub">p</span> + E<span class="sub">k</span></div>
                <div class="formula-result">
                  = <strong>{{ formatEnergy(gameState.totalEnergy) }}</strong>
                </div>
                <div class="formula-desc">总机械能</div>
              </div>

              <div class="formula-note">
                💡 推力做功会改变总机械能 (非保守力)
              </div>
            </div>
          </div>

          <div class="physics-section">
            <div class="section-header" @click="togglePhysicsSection('fuel')">
              <span>⛽ 燃料消耗</span>
              <span class="toggle-icon">{{ physicsSections.fuel ? '▼' : '▶' }}</span>
            </div>
            <div v-show="physicsSections.fuel" class="section-content">
              <div class="formula-item">
                <div class="formula">消耗率 = 推力% × 0.1 kg/s</div>
                <div class="formula-result">
                  {{ (gameState.thrust || 0).toFixed(0) }}% × 0.1 = <strong>{{ ((gameState.thrust || 0) * 0.1).toFixed(2) }} kg/s</strong>
                </div>
                <div class="formula-desc">当前燃料消耗率</div>
              </div>

              <div class="formula-item" :class="{ 'warning': (gameState.fuel || 200) < 50 }">
                <div class="formula">剩余燃料</div>
                <div class="formula-result">
                  <strong>{{ (gameState.fuel || 200).toFixed(1) }} kg</strong>
                  ({{ ((gameState.fuel || 200) / 200 * 100).toFixed(0) }}%)
                </div>
                <div class="fuel-bar-container" style="margin-top: 8px;">
                  <div class="fuel-bar" :style="{ width: ((gameState.fuel || 200) / 200 * 100) + '%' }"></div>
                </div>
              </div>

              <div class="formula-note">
                🎯 得分 = 剩余燃料 × 10 + 高度差<br>
                节约燃料 = 更高分数！
              </div>
            </div>
          </div>
        </div>

        <div class="leaderboard-panel">
          <h3>🏆 排行榜</h3>
          <div class="leaderboard-list">
            <div v-for="(entry, index) in leaderboard" :key="index" class="leaderboard-item">
              <span class="rank">{{ index + 1 }}</span>
              <span class="name">{{ entry.playerName || 'Anonymous' }}</span>
              <span class="score">{{ entry.score }}</span>
            </div>
            <div v-if="leaderboard.length === 0" class="empty-leaderboard">
              暂无记录，成为第一个着陆者！
            </div>
          </div>
        </div>

        <div class="connection-status">
          <span :class="{ 'connected': isConnected, 'disconnected': !isConnected }">
            {{ isConnected ? '🟢 已连接' : '🔴 未连接' }}
          </span>
        </div>
      </div>
    </div>

    <div class="game-help">
      <p>操作说明: 使用滑块或按钮控制推力 | 空格键 = 满推力 | W = 增加推力 | S = 减少推力</p>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'

export default {
  name: 'App',
  setup() {
    const rocketCanvas = ref(null)
    const chartCanvas = ref(null)
    const ws = ref(null)
    const isConnected = ref(false)
    const playerName = ref('')
    const thrustInput = ref(0)
    const leaderboard = ref([])
    
    const physicsSections = ref({
      basic: false,
      forces: true,
      kinematics: false,
      energy: false,
      fuel: false
    })

    const togglePhysicsSection = (section) => {
      physicsSections.value[section] = !physicsSections.value[section]
    }

    const formatEnergy = (energy) => {
      if (!energy) return '0 J'
      if (energy >= 1000000) {
        return (energy / 1000000).toFixed(2) + ' MJ'
      } else if (energy >= 1000) {
        return (energy / 1000).toFixed(2) + ' kJ'
      }
      return energy.toFixed(1) + ' J'
    }
    
    const gameState = ref({
      altitude: 500,
      velocity: 0,
      fuel: 200,
      thrust: 0,
      maxAltitude: 500,
      frame: 0,
      gameOver: false,
      landed: false,
      crashed: false,
      altitudeHistory: [],
      velocityHistory: [],
      score: 0
    })

    const connectWebSocket = () => {
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      const wsUrl = `${protocol}//localhost:8080/game`
      
      ws.value = new WebSocket(wsUrl)
      
      ws.value.onopen = () => {
        console.log('WebSocket connected')
        isConnected.value = true
        sendHeartbeat()
      }
      
      ws.value.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          if (data.type === 'GAME_STATE') {
            gameState.value = { ...gameState.value, ...data }
            drawRocket()
            drawChart()
          } else if (data.type === 'LEADERBOARD') {
            leaderboard.value = data.entries || []
          }
        } catch (e) {
          console.error('Parse error:', e)
        }
      }
      
      ws.value.onclose = () => {
        console.log('WebSocket disconnected')
        isConnected.value = false
        setTimeout(connectWebSocket, 3000)
      }
      
      ws.value.onerror = (error) => {
        console.error('WebSocket error:', error)
      }
    }

    let heartbeatInterval = null
    
    const sendHeartbeat = () => {
      if (heartbeatInterval) clearInterval(heartbeatInterval)
      heartbeatInterval = setInterval(() => {
        if (ws.value && ws.value.readyState === WebSocket.OPEN) {
          sendMessage({ action: 'HEARTBEAT' })
        }
      }, 30000)
    }

    const sendMessage = (msg) => {
      if (ws.value && ws.value.readyState === WebSocket.OPEN) {
        ws.value.send(JSON.stringify(msg))
      }
    }

    const onThrustChange = () => {
      sendMessage({ action: 'SET_THRUST', thrust: thrustInput.value })
    }

    const setThrust = (value) => {
      thrustInput.value = value
      sendMessage({ action: 'SET_THRUST', thrust: value })
    }

    const restartGame = () => {
      thrustInput.value = 0
      sendMessage({ action: 'RESTART' })
    }

    const updatePlayerName = () => {
      if (playerName.value.trim()) {
        sendMessage({ action: 'SET_PLAYER_NAME', playerName: playerName.value.trim() })
      }
    }

    const fetchLeaderboard = () => {
      sendMessage({ action: 'GET_LEADERBOARD' })
    }

    const drawRocket = () => {
      const canvas = rocketCanvas.value
      if (!canvas) return
      
      const ctx = canvas.getContext('2d')
      const width = canvas.width
      const height = canvas.height
      
      ctx.clearRect(0, 0, width, height)
      
      const gradient = ctx.createLinearGradient(0, 0, 0, height)
      gradient.addColorStop(0, '#1a1a2e')
      gradient.addColorStop(0.5, '#16213e')
      gradient.addColorStop(1, '#0f3460')
      ctx.fillStyle = gradient
      ctx.fillRect(0, 0, width, height)
      
      drawStars(ctx, width, height)
      
      const groundHeight = 50
      ctx.fillStyle = '#8b7355'
      ctx.fillRect(0, height - groundHeight, width, groundHeight)
      
      ctx.fillStyle = '#6b5344'
      for (let i = 0; i < width; i += 30) {
        ctx.beginPath()
        ctx.arc(i + Math.random() * 20, height - groundHeight + 10, 3 + Math.random() * 5, 0, Math.PI * 2)
        ctx.fill()
      }
      
      const maxDisplayHeight = 600
      const rocketY = height - groundHeight - (gameState.value.altitude / 500) * (height - groundHeight - 100)
      const rocketX = width / 2
      
      drawRocketAt(ctx, rocketX, Math.max(50, rocketY), gameState.value.thrust)
      
      ctx.fillStyle = '#fff'
      ctx.font = '12px Arial'
      ctx.textAlign = 'left'
      ctx.fillText(`高度: ${gameState.value.altitude.toFixed(1)}m`, 10, 20)
      const vel = gameState.value.velocity
      ctx.fillText(`速度: ${Math.abs(vel).toFixed(2)}m/s ${vel < 0 ? '↑' : '↓'}`, 10, 35)
      ctx.fillText(`燃料: ${gameState.value.fuel.toFixed(1)}kg`, 10, 50)
    }

    const drawStars = (ctx, width, height) => {
      ctx.fillStyle = '#fff'
      for (let i = 0; i < 50; i++) {
        const x = (i * 37) % width
        const y = (i * 53) % (height - 100)
        const size = (i % 3) + 1
        ctx.beginPath()
        ctx.arc(x, y, size, 0, Math.PI * 2)
        ctx.fill()
      }
    }

    const drawRocketAt = (ctx, x, y, thrust) => {
      ctx.save()
      ctx.translate(x, y)
      
      ctx.fillStyle = '#e8e8e8'
      ctx.beginPath()
      ctx.moveTo(-15, 0)
      ctx.lineTo(-10, -60)
      ctx.lineTo(10, -60)
      ctx.lineTo(15, 0)
      ctx.closePath()
      ctx.fill()
      
      ctx.fillStyle = '#c0392b'
      ctx.beginPath()
      ctx.moveTo(-10, -60)
      ctx.lineTo(0, -85)
      ctx.lineTo(10, -60)
      ctx.closePath()
      ctx.fill()
      
      ctx.fillStyle = '#3498db'
      ctx.beginPath()
      ctx.arc(0, -35, 8, 0, Math.PI * 2)
      ctx.fill()
      
      ctx.fillStyle = '#7f8c8d'
      ctx.beginPath()
      ctx.moveTo(-15, -10)
      ctx.lineTo(-30, 0)
      ctx.lineTo(-15, 5)
      ctx.closePath()
      ctx.fill()
      
      ctx.beginPath()
      ctx.moveTo(15, -10)
      ctx.lineTo(30, 0)
      ctx.lineTo(15, 5)
      ctx.closePath()
      ctx.fill()
      
      if (thrust > 0 && gameState.value.fuel > 0) {
        const flameHeight = 20 + (thrust / 100) * 40
        const gradient = ctx.createLinearGradient(0, 5, 0, 5 + flameHeight)
        gradient.addColorStop(0, '#fff')
        gradient.addColorStop(0.3, '#f39c12')
        gradient.addColorStop(1, 'rgba(231, 76, 60, 0)')
        
        ctx.fillStyle = gradient
        ctx.beginPath()
        ctx.moveTo(-8, 0)
        ctx.quadraticCurveTo(-12, 5 + flameHeight / 2, 0, 5 + flameHeight)
        ctx.quadraticCurveTo(12, 5 + flameHeight / 2, 8, 0)
        ctx.closePath()
        ctx.fill()
      }
      
      ctx.restore()
    }

    const drawChart = () => {
      const canvas = chartCanvas.value
      if (!canvas) return
      
      const ctx = canvas.getContext('2d')
      const width = canvas.width
      const height = canvas.height
      
      ctx.clearRect(0, 0, width, height)
      
      ctx.fillStyle = '#1a1a2e'
      ctx.fillRect(0, 0, width, height)
      
      const history = gameState.value.altitudeHistory
      if (history.length < 2) return
      
      const maxPoints = 200
      const startIdx = Math.max(0, history.length - maxPoints)
      const displayData = history.slice(startIdx)
      
      const padding = 40
      const chartWidth = width - padding * 2
      const chartHeight = height - padding * 2
      
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.1)'
      ctx.lineWidth = 1
      for (let i = 0; i <= 4; i++) {
        const y = padding + (chartHeight / 4) * i
        ctx.beginPath()
        ctx.moveTo(padding, y)
        ctx.lineTo(width - padding, y)
        ctx.stroke()
      }
      
      ctx.strokeStyle = '#e74c3c'
      ctx.lineWidth = 2
      ctx.beginPath()
      const maxAlt = 600
      displayData.forEach((val, i) => {
        const x = padding + (i / (displayData.length - 1)) * chartWidth
        const y = padding + chartHeight - (val / maxAlt) * chartHeight
        if (i === 0) {
          ctx.moveTo(x, y)
        } else {
          ctx.lineTo(x, y)
        }
      })
      ctx.stroke()
      
      const velocityData = gameState.value.velocityHistory.slice(startIdx)
      ctx.strokeStyle = '#3498db'
      ctx.lineWidth = 2
      ctx.beginPath()
      const maxVel = 30
      velocityData.forEach((val, i) => {
        const x = padding + (i / (velocityData.length - 1)) * chartWidth
        const normalizedVal = Math.max(-maxVel, Math.min(maxVel, val))
        const y = padding + chartHeight / 2 - (normalizedVal / maxVel) * (chartHeight / 2)
        if (i === 0) {
          ctx.moveTo(x, y)
        } else {
          ctx.lineTo(x, y)
        }
      })
      ctx.stroke()
      
      ctx.strokeStyle = 'rgba(46, 204, 113, 0.5)'
      ctx.setLineDash([5, 5])
      const safeY = padding + chartHeight / 2 - (3 / maxVel) * (chartHeight / 2)
      ctx.beginPath()
      ctx.moveTo(padding, safeY)
      ctx.lineTo(width - padding, safeY)
      ctx.stroke()
      ctx.setLineDash([])
      
      ctx.fillStyle = '#fff'
      ctx.font = '10px Arial'
      ctx.textAlign = 'left'
      ctx.fillText('高度 (红)', padding, 15)
      ctx.fillText('速度 (蓝)', padding + 80, 15)
      ctx.fillText('安全线 (绿)', padding + 160, 15)
    }

    const handleKeyDown = (e) => {
      if (gameState.value.gameOver) return
      
      switch(e.code) {
        case 'Space':
          e.preventDefault()
          setThrust(100)
          break
        case 'KeyW':
          thrustInput.value = Math.min(100, thrustInput.value + 10)
          onThrustChange()
          break
        case 'KeyS':
          thrustInput.value = Math.max(0, thrustInput.value - 10)
          onThrustChange()
          break
        case 'Digit0':
        case 'Numpad0':
          setThrust(0)
          break
      }
    }

    const handleKeyUp = (e) => {
      if (e.code === 'Space') {
        e.preventDefault()
        setThrust(0)
      }
    }

    watch(() => gameState.value.gameOver, (newVal) => {
      if (newVal) {
        fetchLeaderboard()
      }
    })

    onMounted(() => {
      connectWebSocket()
      window.addEventListener('keydown', handleKeyDown)
      window.addEventListener('keyup', handleKeyUp)
      
      nextTick(() => {
        drawRocket()
        drawChart()
      })
      
      setInterval(fetchLeaderboard, 10000)
    })

    onUnmounted(() => {
      if (ws.value) {
        ws.value.close()
      }
      if (heartbeatInterval) {
        clearInterval(heartbeatInterval)
      }
      window.removeEventListener('keydown', handleKeyDown)
      window.removeEventListener('keyup', handleKeyUp)
    })

    return {
      rocketCanvas,
      chartCanvas,
      isConnected,
      playerName,
      thrustInput,
      leaderboard,
      gameState,
      physicsSections,
      togglePhysicsSection,
      formatEnergy,
      onThrustChange,
      setThrust,
      restartGame,
      updatePlayerName,
      Math
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  min-height: 100vh;
  color: #fff;
}

.game-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}

.game-header h1 {
  font-size: 28px;
  color: #f39c12;
}

.name-input {
  padding: 8px 15px;
  border: 1px solid #3498db;
  border-radius: 5px;
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  font-size: 14px;
}

.name-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.game-layout {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.left-panel {
  flex: 1;
}

.right-panel {
  width: 420px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.game-canvas-container {
  position: relative;
  background: #000;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.5);
}

canvas {
  display: block;
}

.game-over-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
}

.game-over-content {
  text-align: center;
  padding: 30px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 15px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.success-text {
  color: #2ecc71;
  font-size: 32px;
  margin-bottom: 15px;
}

.fail-text {
  color: #e74c3c;
  font-size: 32px;
  margin-bottom: 15px;
}

.score-text {
  font-size: 24px;
  color: #f39c12;
  margin: 15px 0;
}

.hint {
  color: #95a5a6;
  font-size: 12px;
  margin: 10px 0;
}

.restart-btn {
  padding: 12px 30px;
  margin-top: 20px;
  background: #3498db;
  border: none;
  border-radius: 5px;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.restart-btn:hover {
  background: #2980b9;
}

.controls-panel {
  margin-top: 15px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}

.control-group {
  margin-bottom: 15px;
}

.control-group label {
  display: block;
  margin-bottom: 10px;
  color: #bdc3c7;
}

.thrust-slider {
  width: 100%;
  height: 8px;
  -webkit-appearance: none;
  background: linear-gradient(to right, #2ecc71, #f39c12, #e74c3c);
  border-radius: 4px;
  outline: none;
}

.thrust-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 20px;
  height: 20px;
  background: #fff;
  border-radius: 50%;
  cursor: pointer;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.3);
}

.thrust-value {
  text-align: center;
  font-size: 18px;
  color: #f39c12;
  margin-top: 5px;
  font-weight: bold;
}

.quick-controls {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.thrust-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-weight: bold;
  transition: transform 0.1s, opacity 0.2s;
}

.thrust-btn:hover {
  transform: scale(1.05);
}

.thrust-btn.zero { background: #95a5a6; color: #fff; }
.thrust-btn.low { background: #2ecc71; color: #fff; }
.thrust-btn.med { background: #f39c12; color: #fff; }
.thrust-btn.high { background: #e67e22; color: #fff; }
.thrust-btn.full { background: #e74c3c; color: #fff; }

.instruments-panel,
.charts-panel,
.leaderboard-panel {
  padding: 15px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}

.instruments-panel h3,
.charts-panel h3,
.leaderboard-panel h3 {
  margin-bottom: 15px;
  color: #f39c12;
  font-size: 16px;
}

.instrument-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.instrument {
  padding: 10px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  text-align: center;
}

.inst-label {
  font-size: 12px;
  color: #95a5a6;
  margin-bottom: 5px;
}

.inst-value {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
}

.inst-value.warning {
  color: #f39c12;
}

.inst-value.danger {
  color: #e74c3c;
}

.inst-hint {
  font-size: 10px;
  color: #e74c3c;
  margin-top: 3px;
}

.fuel-bar-container {
  width: 100%;
  height: 8px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 4px;
  margin: 8px 0;
  overflow: hidden;
}

.fuel-bar {
  height: 100%;
  background: linear-gradient(to right, #e74c3c, #f39c12, #2ecc71);
  transition: width 0.1s;
}

.thrust-display {
  padding: 5px 10px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  font-size: 18px;
  font-weight: bold;
  transition: all 0.1s;
}

.thrust-display.active {
  background: #f39c12;
  color: #000;
}

.leaderboard-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.leaderboard-item {
  display: flex;
  align-items: center;
  padding: 10px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 5px;
}

.rank {
  width: 30px;
  text-align: center;
  font-weight: bold;
  color: #f39c12;
}

.name {
  flex: 1;
  margin-left: 10px;
}

.score {
  font-weight: bold;
  color: #2ecc71;
}

.empty-leaderboard {
  text-align: center;
  padding: 20px;
  color: #95a5a6;
  font-size: 14px;
}

.connection-status {
  text-align: center;
  padding: 10px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 5px;
  font-size: 14px;
}

.connected {
  color: #2ecc71;
}

.disconnected {
  color: #e74c3c;
}

.physics-panel {
  padding: 15px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}

.physics-panel h3 {
  margin-bottom: 15px;
  color: #3498db;
  font-size: 16px;
}

.physics-section {
  margin-bottom: 10px;
  border-radius: 8px;
  overflow: hidden;
  background: rgba(0, 0, 0, 0.2);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  cursor: pointer;
  background: rgba(52, 152, 219, 0.1);
  transition: background 0.2s;
  user-select: none;
}

.section-header:hover {
  background: rgba(52, 152, 219, 0.2);
}

.section-header span:first-child {
  font-size: 14px;
  font-weight: 500;
  color: #ecf0f1;
}

.toggle-icon {
  font-size: 12px;
  color: #95a5a6;
  transition: transform 0.2s;
}

.section-content {
  padding: 12px;
  background: rgba(0, 0, 0, 0.15);
}

.formula-note {
  padding: 8px 12px;
  margin-bottom: 10px;
  background: rgba(52, 152, 219, 0.1);
  border-radius: 6px;
  font-size: 12px;
  color: #85c1e9;
  border-left: 3px solid #3498db;
}

.formula-note.warning-note {
  background: rgba(241, 196, 15, 0.1);
  border-left-color: #f1c40f;
  color: #f1c40f;
}

.formula-item {
  padding: 10px 12px;
  margin-bottom: 8px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 6px;
  border-left: 3px solid transparent;
  transition: all 0.2s;
}

.formula-item:last-child {
  margin-bottom: 0;
}

.formula-item.highlight {
  border-left-color: #e74c3c;
  background: rgba(231, 76, 60, 0.1);
}

.formula-item.important {
  border-left-color: #f39c12;
  background: rgba(243, 156, 18, 0.15);
}

.formula-item.active {
  border-left-color: #2ecc71;
  background: rgba(46, 204, 113, 0.1);
}

.formula-item.warning {
  border-left-color: #f1c40f;
  background: rgba(241, 196, 15, 0.1);
}

.formula {
  font-size: 15px;
  font-family: 'Consolas', 'Monaco', monospace;
  color: #ecf0f1;
  margin-bottom: 4px;
}

.formula .sub {
  font-size: 11px;
  vertical-align: sub;
  color: #95a5a6;
}

.formula-calc {
  font-size: 12px;
  color: #7f8c8d;
  font-family: 'Consolas', 'Monaco', monospace;
  margin-bottom: 4px;
}

.formula-result {
  font-size: 16px;
  font-weight: bold;
  color: #2ecc71;
  margin-bottom: 2px;
}

.formula-result strong {
  color: #f39c12;
}

.formula-desc {
  font-size: 11px;
  color: #95a5a6;
}

.formula-desc .warning {
  color: #e74c3c;
  font-weight: bold;
}

.formula-desc .direction {
  margin-left: 8px;
  padding: 2px 8px;
  background: rgba(52, 152, 219, 0.2);
  border-radius: 4px;
  color: #3498db;
  font-weight: 500;
}

.formula-divider {
  height: 1px;
  background: linear-gradient(to right, transparent, rgba(255, 255, 255, 0.3), transparent);
  margin: 12px 0;
}

.game-help {
  text-align: center;
  padding: 15px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  color: #95a5a6;
  font-size: 14px;
}
</style>
