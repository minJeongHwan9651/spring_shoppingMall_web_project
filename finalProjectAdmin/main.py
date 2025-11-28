import asyncio
import logging
from aiogram import Bot, Dispatcher
from config import settings
from handlers import report  # ⬅️ 1. 핸들러 임포트

logging.basicConfig(level=logging.INFO)

bot = Bot(token=settings.BOT_TOKEN)
dp = Dispatcher()

# ⬅️ 2. 라우터 등록 (이 줄이 없으면 명령어를 못 알아들어요!)
dp.include_router(report.router)

async def main():
    logging.info("🚀 봇 서버 가동! Spring Boot와 연결 준비 완료.")
    
    # (선택) 켜졌을 때 알림
    try:
        await bot.send_message(chat_id=settings.ADMIN_ID, text="🤖 봇이 준비되었습니다. /report 를 입력해보세요!")
    except:
        pass

    await dp.start_polling(bot)

if __name__ == "__main__":
    asyncio.run(main())