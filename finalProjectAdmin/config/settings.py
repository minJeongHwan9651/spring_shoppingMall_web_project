import os
from dotenv import load_dotenv

# .env 파일 로드
load_dotenv()

# 환경변수 가져오기 (없으면 에러 발생시켜서 실수를 방지함)
BOT_TOKEN = os.getenv("BOT_TOKEN")
ADMIN_ID = int(os.getenv("ADMIN_ID"))
API_BASE_URL = os.getenv("API_BASE_URL")
API_KEY = os.getenv("API_KEY")

if not BOT_TOKEN or not API_KEY:
    raise ValueError("필수 환경변수(BOT_TOKEN, API_KEY)가 설정되지 않았습니다.")