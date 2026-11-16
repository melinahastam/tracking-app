"""Reduced Flask sample derived from the tracking backend architecture.

Token implementation, operational logging and production configuration are
intentionally omitted from this public portfolio repository.
"""

import os
from datetime import datetime, timezone

import pyodbc
from flask import Flask, jsonify, request


app = Flask(__name__)


def connect():
    """Build the connection from environment variables, never hard-coded values."""
    return pyodbc.connect(
        ";".join(
            [
                "DRIVER={ODBC Driver 18 for SQL Server}",
                f"SERVER={os.environ['TRACKING_DB_SERVER']}",
                f"DATABASE={os.environ['TRACKING_DB_NAME']}",
                f"UID={os.environ['TRACKING_DB_USER']}",
                f"PWD={os.environ['TRACKING_DB_PASSWORD']}",
                "Encrypt=yes",
                "TrustServerCertificate=no",
            ]
        ),
        timeout=10,
    )


def authenticated_user_id() -> int | None:
    """Verify a signed Bearer token and return its subject (implementation private)."""
    raise NotImplementedError("Token verification is not included in the showcase")


@app.post("/api/tracking/location")
def save_location():
    user_id = authenticated_user_id()
    if user_id is None:
        return jsonify(success=False, message="Unauthorized"), 401

    payload = request.get_json(silent=True) or {}
    try:
        latitude = float(payload["lat"])
        longitude = float(payload["lon"])
        recorded_at = datetime.fromisoformat(payload["recorded_at"])
        if not (-90 <= latitude <= 90 and -180 <= longitude <= 180):
            raise ValueError("Coordinates are out of range")
        if recorded_at.tzinfo is None:
            raise ValueError("Timezone is required")
    except (KeyError, TypeError, ValueError):
        return jsonify(success=False, message="Invalid location"), 400

    with connect() as connection:
        row = connection.cursor().execute(
            """
            INSERT INTO dbo.locations (user_id, lat, lon, recorded_at)
            OUTPUT INSERTED.id
            VALUES (?, ?, ?, ?)
            """,
            user_id,
            latitude,
            longitude,
            recorded_at.astimezone(timezone.utc).replace(tzinfo=None),
        ).fetchone()
        connection.commit()

    return jsonify(success=True, location_id=int(row[0])), 201


@app.get("/api/tracking/health")
def health():
    """A minimal liveness response; production readiness checks are private."""
    return jsonify(success=True, service="tracking-api")
