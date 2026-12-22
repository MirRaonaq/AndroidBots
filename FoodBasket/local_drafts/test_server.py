import http.client
import io
import json
import threading
import unittest
from unittest.mock import patch
from urllib.error import URLError

from server import DraftHandler, MAX_IMAGE_BYTES, ThreadingHTTPServer


class DraftServerTest(unittest.TestCase):
    photo = b"\xff\xd8test-image\xff\xd9"
    draft = {"title": "Apples", "category": "Produce", "description": "Red apples in a bowl."}

    def setUp(self):
        self.server = ThreadingHTTPServer(("127.0.0.1", 0), DraftHandler)
        self.server.api_key = "test-key"
        self.server.model = "test-model"
        self.thread = threading.Thread(target=self.server.serve_forever)
        self.thread.start()
        self.addCleanup(self.server.server_close)
        self.addCleanup(self.thread.join)
        self.addCleanup(self.server.shutdown)

    def post(self, image, content_type="image/jpeg", declared_length=None):
        connection = http.client.HTTPConnection(*self.server.server_address, timeout=5)
        try:
            headers = {"Content-Type": content_type}
            if declared_length is not None:
                headers["Content-Length"] = str(declared_length)
            connection.request("POST", "/draft", image, headers)
            response = connection.getresponse()
            return response.status, response.read()
        finally:
            connection.close()

    def provider_reply(self, message):
        return io.BytesIO(json.dumps({"choices": [{"message": message}]}).encode())

    @patch("server.urlopen")
    def test_sends_only_photo_and_returns_three_editable_fields(self, upstream):
        upstream.return_value = self.provider_reply({"content": json.dumps(self.draft)})
        status, body = self.post(self.photo)
        self.assertEqual(status, 200)
        self.assertEqual(json.loads(body), self.draft)
        request = upstream.call_args.args[0]
        payload = json.loads(request.data)
        self.assertEqual(request.get_header("Authorization"), "Bearer test-key")
        self.assertEqual(payload["model"], "test-model")
        self.assertEqual(payload["messages"][1]["content"], [
            {"type": "image_url", "image_url": {
                "url": "data:image/jpeg;base64,/9h0ZXN0LWltYWdl/9k=", "detail": "low",
            }},
        ])
        schema = payload["response_format"]["json_schema"]["schema"]
        self.assertEqual(set(schema["required"]), set(self.draft))
        self.assertFalse(schema["additionalProperties"])

    @patch("server.urlopen")
    def test_invalid_images_do_not_reach_provider(self, upstream):
        self.assertEqual(self.post(b"not-a-jpeg")[0], 400)
        self.assertEqual(self.post(self.photo, "text/plain")[0], 415)
        self.assertEqual(self.post(b"", declared_length=MAX_IMAGE_BYTES + 1)[0], 413)
        upstream.assert_not_called()

    @patch("server.urlopen")
    def test_api_failure_refusal_and_unexpected_fields_return_error(self, upstream):
        upstream.side_effect = [
            URLError("unavailable"),
            self.provider_reply({"refusal": "Cannot help"}),
            self.provider_reply({"content": json.dumps(dict(self.draft, allergens="None"))}),
        ]
        for _ in range(3):
            status, body = self.post(self.photo)
            self.assertEqual(status, 502)
            self.assertNotIn(b"test-key", body)


if __name__ == "__main__":
    unittest.main()
