import requests
import logging
from config import settings

# 1. 일일 리포트 데이터 가져오기
def get_daily_metrics():
    url = f"{settings.API_BASE_URL}/daily-metrics"
    headers = {"X-API-KEY": settings.API_KEY}
    
    try:
        # 스프링 서버로 요청 발사! (5초 안에 답 없으면 에러)
        response = requests.get(url, headers=headers, timeout=5)
        response.raise_for_status() # 200 OK가 아니면 에러 발생시킴
        
        return response.json() # JSON 데이터를 파이썬 딕셔너리로 변환해서 반환
        
    except requests.exceptions.RequestException as e:
        logging.error(f"API 호출 실패: {e}")
        return None