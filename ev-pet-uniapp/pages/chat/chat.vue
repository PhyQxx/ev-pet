<template>
  <view class="chat-container">
    <!-- Header -->
    <view class="header">
      <view class="pet-mini-avatar"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
      <view class="header-info">
        <text class="pet-header-name">{{ petInfo?.name || '小福' }}</text>
        <text class="pet-header-status">
          <view class="status-dot"></view>
          在线 · AI 宠物
        </text>
      </view>
      <view class="header-actions">
        <button class="icon-btn" @click="showToast('语音通话')">
          <image class="ev-icon" src="/static/ui/chat.png" mode="aspectFit" />
        </button>
        <button class="icon-btn" @click="showToast('宠物详情')">
          <image class="ev-icon" src="/static/ui/gear.png" mode="aspectFit" />
        </button>
      </view>
    </view>

    <!-- Chat Messages -->
    <scroll-view class="chat-area" scroll-y :scroll-top="scrollTop" scroll-with-animation>
      <view class="msg-date-divider">今天</view>

      <view :class="msg.role === 'user' ? 'msg-user' : 'msg-pet'" v-for="(msg, index) in messages" :key="index">
        <view class="msg-pet-avatar" v-if="msg.role !== 'user'"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
        <view :class="msg.role === 'user' ? 'msg-user-content' : 'msg-pet-content'">
          <view :class="msg.role === 'user' ? 'msg-bubble-user' : 'msg-bubble-pet'">{{ msg.content }}</view>
          <view class="msg-reaction" v-if="msg.reactions && msg.reactions.length">
            <view class="reaction-chip" v-for="r in msg.reactions" :key="r.emoji" @click="addReaction(r)">
              <text class="emoji">{{ r.emoji }}</text>
              <text class="count">{{ r.count }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- Typing Indicator -->
      <view class="typing-indicator" v-if="loading">
        <view class="msg-pet-avatar" style="width:32px;height:32px;font-size:18px;"><image class="ev-pet-art" src="/static/ui/fox.png" mode="aspectFit" /></view>
        <view>
          <view class="typing-dots">
            <view class="typing-dot"></view>
            <view class="typing-dot"></view>
            <view class="typing-dot"></view>
          </view>
          <view class="typing-label">小福正在输入...</view>
        </view>
      </view>
    </scroll-view>

    <!-- Quick Replies -->
    <view class="quick-replies">
      <view class="quick-reply" v-for="reply in quickReplies" :key="reply" @click="sendQuickReply(reply)">{{ reply }}</view>
    </view>

    <!-- Input Area -->
    <view class="input-area">
      <textarea
        class="input-box"
        v-model="inputText"
        placeholder="和小福说点什么..."
        :rows="1"
        @input="autoGrow"
        @confirm="sendMessage"
        confirm-type="send"
      ></textarea>
      <button class="send-btn" @click="sendMessage">
        <image class="ev-icon" src="/static/ui/arrow.png" mode="aspectFit" />
      </button>
    </view>
  </view>
</template>

<script>
import { chat as chatApi } from '@/utils/api.js'
import { store } from '@/store/index.js'

export default {
  data() {
    return {
      store,
      messages: [],
      inputText: '',
      loading: false,
      scrollTop: 0,
      quickReplies: ['今天心情怎么样？', '小福饿了吗？', '想你了~', '给你取个新名字', '一起玩游戏吗？']
    }
  },
  computed: {
    petInfo() { return this.store.petInfo },
    petEmoji() {
      return this.store.petEmoji
    }
  },
  onLoad() {
    this.loadHistory()
    this.store.loadPetInfo()
  },
  methods: {
    loadHistory() {
      chatApi.getHistory()
        .then(history => {
          this.messages = history || []
          this.scrollToBottom()
        })
        .catch(err => {
          // Add welcome message as fallback
          this.messages = [
            { role: 'assistant', content: '主人早上好呀~ 🌸 昨晚睡得好香，梦到我们去海边玩了！', reactions: [{ emoji: '❤️', count: 12 }, { emoji: '😊', count: 8 }] },
            { role: 'user', content: '小福早上好！今天天气怎么样？' },
            { role: 'assistant', content: '今天天气超好的！☀️ 气温22度，微风，很适合出去散步哦~ 主人今天有什么计划吗？', reactions: [{ emoji: '✨', count: 5 }] },
            { role: 'user', content: '今天想带你去打工赚金币！' },
            { role: 'assistant', content: '好呀好呀！💼 我已经准备好了，随时可以出发！打工可以获得金币，然后用金币给我买新衣服好不好？🦊✨', reactions: [{ emoji: '💰', count: 3 }, { emoji: '😆', count: 6 }] }
          ]
          this.scrollToBottom()
        })
    },
    sendMessage() {
      const content = this.inputText.trim()
      if (!content || this.loading) return

      this.inputText = ''
      this.loading = true

      // Add user message
      this.messages.push({ role: 'user', content })
      this.scrollToBottom()

      chatApi.send(content)
        .then(response => {
          this.loading = false
          this.messages.push({ role: 'assistant', content: response, reactions: [] })
          this.scrollToBottom()
          this.store.loadPetInfo()
        })
        .catch(err => {
          this.loading = false
          uni.showToast({ title: '发送失败', icon: 'none' })
        })
    },
    sendQuickReply(reply) {
      this.inputText = reply
      this.sendMessage()
    },
    scrollToBottom() {
      this.$nextTick(() => {
        this.scrollTop = this.messages.length * 1000
      })
    },
    autoGrow(e) {
      // Handled natively by textarea
    },
    showToast(msg) {
      uni.showToast({ title: msg, icon: 'none' })
    },
    addReaction(r) {
      r.count++
    }
  }
}
</script>

<style scoped>
page {
  --primary: #367d62;
  --primary-dark: #28664e;
  --primary-light: #e4f0df;
  --secondary: #73b3bf;
  --purple: #367d62;
  --purple-light: #e4f0df;
  --yellow: #f4d89b;
  --bg: #e3e9db;
  --bg-page: #f7f3eb;
  --text: #283e34;
  --text-secondary: #6b7b71;
  --text-muted: #68786d;
  --radius: 20px;
  --radius-sm: 12px;
  --radius-full: 999px;
}

.chat-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f3eb;
}

/* Header */
.header {
  padding: 10px 16px;
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(16px);
  display: flex;
  align-items: center;
  gap: 12px;
  position: sticky;
  top: 0;
  z-index: 10;
  border-bottom: 1px solid rgba(255,255,255,0.6);
}
.pet-mini-avatar {
  width: 36px; height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border: 2px solid white;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px;
  box-shadow: 0 2px 8px rgba(54,125,98,0.3);
  flex-shrink: 0;
}
.header-info { flex: 1; }
.pet-header-name { font-size: 15px; font-weight: 700; color: #283e34; display: block; }
.pet-header-status {
  font-size: 11px;
  color: #68786d;
  display: flex; align-items: center; gap: 4px;
}
.status-dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: #367d62;
  animation: blinkDot 2s ease-in-out infinite;
}
@keyframes blinkDot {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}
.header-actions { display: flex; gap: 8px; }
.icon-btn {
  width: 34px; height: 34px;
  border-radius: 50%;
  border: none;
  background: #f7f3eb;
  color: #6b7b71;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; transition: all 150ms;
  padding: 0;
}
.icon-btn:active { transform: scale(0.92); background: #e4f0df; }
.icon-btn svg { width: 16px; height: 16px; }

/* Chat Messages */
.chat-area {
  flex: 1;
  overflow-y: auto;
  padding: 16px 16px 8px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  scroll-behavior: smooth;
}
.chat-area::-webkit-scrollbar { width: 0; }

.msg-date-divider {
  text-align: center;
  font-size: 11px;
  color: #68786d;
  padding: 4px 0;
  position: relative;
}

.msg-pet {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  animation: msgIn 300ms ease;
}
@keyframes msgIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
.msg-pet-avatar {
  width: 32px; height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border: 1.5px solid white;
  display: flex; align-items: center; justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.msg-pet-content { display: flex; flex-direction: column; gap: 4px; max-width: 75%; }
.msg-bubble-pet {
  background: #e4f0df;
  border-radius: 4px 20px 20px 20px;
  padding: 10px 14px;
  font-size: 14px;
  color: #283e34;
  line-height: 1.7;
  box-shadow: 0 2px 8px rgba(40,62,52,0.06);
  position: relative;
}
.msg-bubble-pet::before {
  content: '';
  position: absolute;
  bottom: 0; left: -6px;
  width: 12px; height: 12px;
  background: #e4f0df;
  border-radius: 50%;
}
.msg-reaction {
  display: flex;
  gap: 6px;
  margin-left: 4px;
}
.reaction-chip {
  display: flex; align-items: center; gap: 3px;
  padding: 3px 8px;
  border-radius: 999px;
  background: white;
  font-size: 12px;
  box-shadow: 0 1px 4px rgba(40,62,52,0.08);
  border: 1px solid rgba(54,125,98,0.3);
  cursor: pointer;
  transition: all 150ms;
}
.reaction-chip .emoji { font-size: 14px; }
.reaction-chip .count { font-size: 11px; color: #6b7b71; }
.reaction-chip:active { transform: scale(0.93); }

.msg-user {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  justify-content: flex-end;
  animation: msgIn 300ms ease;
}
.msg-user-content { display: flex; flex-direction: column; gap: 4px; max-width: 75%; align-items: flex-end; }
.msg-bubble-user {
  background: linear-gradient(135deg, #e4f0df, #e4f0df);
  border-radius: 16px 4px 20px 20px;
  padding: 10px 14px;
  font-size: 14px;
  color: #283e34;
  line-height: 1.7;
  box-shadow: 0 2px 8px rgba(54,125,98,0.2);
}
.msg-time { font-size: 10px; color: #68786d; }

/* Typing Indicator */
.typing-indicator {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  animation: msgIn 300ms ease;
}
.typing-dots {
  display: flex; gap: 3px; align-items: center;
  background: #e4f0df;
  border-radius: 4px 20px 20px 20px;
  padding: 12px 16px;
}
.typing-dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: #367d62;
  animation: typingBounce 1.2s ease-in-out infinite;
}
.typing-dot:nth-child(2) { animation-delay: 0.2s; }
.typing-dot:nth-child(3) { animation-delay: 0.4s; }
@keyframes typingBounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-6px); }
}
.typing-label { font-size: 11px; color: #68786d; margin-top: 4px; }

/* Quick Replies */
.quick-replies {
  padding: 6px 16px 8px;
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: calc(6px + env(safe-area-inset-bottom));
}
.quick-replies::-webkit-scrollbar { display: none; }
.quick-reply {
  flex-shrink: 0;
  padding: 7px 14px;
  border-radius: 999px;
  background: rgba(255,255,255,0.9);
  border: 1.5px solid #e4f0df;
  color: #28664e;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 150ms;
  white-space: nowrap;
  font-family: inherit;
}
.quick-reply:active { background: #e4f0df; transform: scale(0.96); }

/* Input Area */
.input-area {
  padding: 8px 16px 12px;
  background: rgba(255,255,255,0.92);
  backdrop-filter: blur(16px);
  border-top: 1px solid rgba(255,255,255,0.8);
  display: flex;
  gap: 10px;
  align-items: flex-end;
  padding-bottom: calc(8px + env(safe-area-inset-bottom));
}
.input-box {
  flex: 1;
  background: #f7f3eb;
  border: 1.5px solid rgba(54,125,98,0.3);
  border-radius: 16px;
  padding: 10px 16px;
  font-size: 14px;
  color: #283e34;
  outline: none;
  resize: none;
  max-height: 120px;
  font-family: inherit;
  transition: border-color 200ms;
  line-height: 1.5;
}
.input-box:focus { border-color: #367d62; box-shadow: 0 0 0 3px rgba(54,125,98,0.1); }
.input-box::placeholder { color: #68786d; }
.send-btn {
  width: 44px; height: 44px;
  border-radius: 50%;
  border: none;
  background: #367d62;
  color: white;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  transition: all 150ms;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(54,125,98,0.4);
  padding: 0;
}
.send-btn:active { transform: scale(0.9); box-shadow: 0 2px 6px rgba(54,125,98,0.3); }
.send-btn svg { width: 18px; height: 18px; }

/* 治愈小岛：统一功能图标尺寸、宠物插画和触控反馈。 */
.ev-icon { width: 22px; height: 22px; flex-shrink: 0; display: inline-block; vertical-align: middle; }
.ev-pet-art { width: 100%; height: 100%; display: block; }
.ev-brand-art { width: 146rpx; height: 146rpx; display: block; }
.pet-mini-avatar,.msg-pet-avatar { border-radius:12px; overflow:hidden; } .send-btn .ev-icon { width:20px;height:20px; } .input-box { color:#283e34; } .msg-bubble-user { background:#367d62; color:#fffdfa; } .quick-reply { background:#e4f0df; color:#283e34; }

/* 小屏下消息区独立滚动；输入栏和原生 TabBar 始终可见。 */
.chat-container { width:100%; box-sizing:border-box; height:calc(100vh - var(--window-top, 0px) - var(--window-bottom, 0px)); overflow:hidden; }
.header,.chat-area,.quick-replies,.input-area { width:100%; box-sizing:border-box; min-width:0; }
.header,.quick-replies,.input-area { flex-shrink:0; }
.chat-area { min-height:0; height:0; flex:1; padding:14px 16px 8px; }
.msg-pet-content,.msg-user-content { min-width:0; }
.msg-bubble-user,.msg-bubble-pet { overflow-wrap:anywhere; }
.quick-replies { padding-bottom:7px; }
.input-area { padding:8px 12px; }
.input-box { width:0; min-width:0; min-height:42px; height:42px; box-sizing:border-box; }
.send-btn { margin:0; background:#e4f0df; border:1px solid #367d62; box-shadow:none; }
</style>
