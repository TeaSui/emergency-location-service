# Claude Automation Test Repo

A test repository for Claude Code automation workflow

## Description

This repository serves as a testing ground for Claude Code automation workflows and processes. It provides a controlled environment to verify automated development tasks, code generation, and integration workflows.

## Getting Started

### Prerequisites

- Java 17 or higher
- Gradle 8.x
- Docker (for Redis cache)

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd emergency-location-service
   ```

2. Set up environment variables:
   ```bash
   export WHAT3WORDS_API_KEY=your_api_key_here
   ```

3. Start Redis cache (optional):
   ```bash
   docker run -d --name redis -p 6379:6379 redis:7-alpine
   ```

4. Build and run the application:
   ```bash
   ./gradlew bootRun
   ```

### Configuration

The application can be configured through the following environment variables:

- `WHAT3WORDS_API_KEY`: Your What3Words API key
- `REDIS_HOST`: Redis host (default: localhost)
- `REDIS_PORT`: Redis port (default: 6379)

## License

MIT License

Copyright (c) 2024 Claude Automation Test Repo

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.