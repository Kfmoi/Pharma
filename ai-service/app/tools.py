import httpx
from anthropic import beta_tool

from .config import settings


def build_tools(token: str | None) -> list:
    headers = {"Authorization": f"Bearer {token}"} if token else {}

    def _get(path: str, params: dict | None = None) -> str:
        try:
            response = httpx.get(f"{settings.backend_url}{path}", params=params, headers=headers, timeout=10.0)
            response.raise_for_status()
            return str(response.json())
        except httpx.HTTPStatusError as exc:
            return f"Backend request failed with status {exc.response.status_code}: {exc.response.text}"
        except httpx.HTTPError as exc:
            return f"Backend request failed: {exc}"

    @beta_tool
    def search_medications(query: str) -> str:
        """Search the pharmacy's medication catalog by name.

        Args:
            query: Partial or full medication name to search for, e.g. "ibuprofen".
        """
        return _get("/api/medications", {"q": query})

    @beta_tool
    def list_inventory(low_stock_only: bool = False) -> str:
        """List the pharmacy's current inventory batches.

        Args:
            low_stock_only: If true, only return batches at or below their reorder threshold.
        """
        return _get("/api/inventory", {"lowStockOnly": low_stock_only})

    @beta_tool
    def search_patients(query: str = "") -> str:
        """Search the pharmacy's patients by name (case-insensitive substring match).

        Args:
            query: Partial or full patient name. Leave blank to list all patients.
        """
        result = _get("/api/patients")
        if not query:
            return result
        try:
            import ast

            patients = ast.literal_eval(result)
            matches = [p for p in patients if query.lower() in p.get("name", "").lower()]
            return str(matches)
        except (ValueError, SyntaxError):
            return result

    @beta_tool
    def get_patient_prescriptions(patient_id: int) -> str:
        """List all prescriptions for a specific patient, including dosage schedules and refill counts.

        Args:
            patient_id: The numeric ID of the patient.
        """
        return _get(f"/api/patients/{patient_id}/prescriptions")

    @beta_tool
    def list_open_alerts() -> str:
        """List open alerts for the pharmacy: low stock, expiring inventory, and exhausted refills."""
        return _get("/api/alerts")

    return [search_medications, list_inventory, search_patients, get_patient_prescriptions, list_open_alerts]
