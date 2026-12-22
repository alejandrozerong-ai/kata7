import random
from locust import HttpUser, task, between


class FibonacciUser(HttpUser):
    wait_time = between(0.1, 0.5)

    @task
    def get_sequence(self):
        n = random.randint(0, 47)
        self.client.get(f"/?n={n}", name="/?n=[n]")