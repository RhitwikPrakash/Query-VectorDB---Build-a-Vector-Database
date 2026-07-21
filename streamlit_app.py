from pathlib import Path
import json
import os

import streamlit as st
import streamlit.components.v1 as components


PROJECT_ROOT = Path(__file__).parent
DEFAULT_BACKEND_URL = (
    "https://trigger-formats-battery-functioning.trycloudflare.com"
)


def backend_url() -> str:
    configured_url = os.getenv("QUERY_VECTOR_DB_BACKEND_URL", "")

    try:
        configured_url = st.secrets.get("BACKEND_URL", configured_url)
    except FileNotFoundError:
        pass

    return (configured_url or DEFAULT_BACKEND_URL).rstrip("/")


def build_frontend_document(api_origin: str) -> str:
    index_html = (PROJECT_ROOT / "frontend" / "index.html").read_text(
        encoding="utf-8"
    )
    styles = (PROJECT_ROOT / "frontend" / "css" / "styles.css").read_text(
        encoding="utf-8"
    )
    api_script = (PROJECT_ROOT / "frontend" / "js" / "api.js").read_text(
        encoding="utf-8"
    )
    app_script = (PROJECT_ROOT / "frontend" / "js" / "app.js").read_text(
        encoding="utf-8"
    )

    api_script = api_script.replace("export const api =", "const api =")
    app_script = app_script.replace(
        'import {api} from "./api.js?v=theme-20260721";',
        ""
    )

    public_api = f"{api_origin}/api"
    configuration = (
        "<script>globalThis.QUERY_VECTOR_DB_API_BASE = "
        f"{json.dumps(public_api)};</script>"
    )

    document = index_html.replace(
        '<link rel="stylesheet" href="css/styles.css">',
        f"<style>{styles}</style>"
    )
    document = document.replace(
        '<script type="module" src="js/app.js?v=theme-20260721"></script>',
        configuration
        + f"<script>{api_script}</script>"
        + f"<script>{app_script}</script>"
    )

    return document


st.set_page_config(
    page_title="Query VectorDB Search",
    layout="wide",
    initial_sidebar_state="collapsed"
)

st.markdown(
    """
    <style>
        #MainMenu, header, footer {display: none !important;}
        .block-container {
            max-width: 100% !important;
            padding: 0 !important;
        }
        iframe[title="streamlit-component"] {
            display: block;
            border: 0;
        }
    </style>
    """,
    unsafe_allow_html=True
)

components.html(
    build_frontend_document(backend_url()),
    height=1050,
    scrolling=False
)
