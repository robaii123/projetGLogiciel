# 🛤️ IDFTransportPathFinder

**IDFTransportPathFinder** is a Java application designed to extract, process, and interact with public transport data from Île-de-France Mobilités. It enables users to compute optimal routes (shortest distance or fastest travel time) between stops using Dijkstra's algorithm, with optional GUI and schedule generation support.

## 🚀 Features

- ✅ Extracts real-world data directly from IDFM open data APIs
- ✅ Builds a graph network of transport stops and lines
- ✅ Computes:
  - Shortest **distance-based** route
  - Fastest **time-based** route (with schedule support)
- ✅ CLI interface for interactive queries
- ✅ Optional JavaFX-based GUI interface
- ✅ CSV output and optional schedule generation (`horaire.csv`)
- ✅ Support for transport mode classification (Bus, Métro, RER, etc.)

## 📁 Project Structure

```
.
├── src/
│   ├── main/java/fr/u_paris/project/
│   │   ├── App.java                 # Main application entry
│   │   ├── Data/                   # Data classes: Network, Stop, Segment
│   │   ├── Algo/                   # Dijkstra algorithm logic
│   │   ├── idfm/                   # IDFMNetworkExtractor to fetch network data
│   │   ├── Horaire/                # ScheduleGenerator for time-based routes
│   │   └── utils/                  # CSV parsing, GPS utilities
│
├── resources/
│   ├── application.properties      # Metadata for --info flag
│   └── uparis_logo_rvb.png         # (Optional) branding
```

## 🛠️ Build & Run

### ✅ Prerequisites

- Java 17+
- Maven 3.6+
- Internet connection (for fetching IDFM data)

### 🔧 Build

```bash
mvn clean package
```

This will generate a runnable JAR with dependencies in `target/`.

### ▶️ Run

```bash
java -jar target/project-<version>-jar-with-dependencies.jar [options]
```

#### Options

| Option       | Description                                      |
|--------------|--------------------------------------------------|
| `--info`     | Display application metadata (name, version...)  |
| `--gui`      | Launch JavaFX graphical user interface           |
| `--debug`    | Print network graph adjacency list               |
| `--time`     | Generate `horaire.csv` file for time-aware routing |

### 🧪 Example

```
java -jar target/project-2024.1.0.0-SNAPSHOT-jar-with-dependencies.jar --time
```

Then answer:
```
🚉 Quelle est la gare de départ ? Gare de Meaux
🏁 Quelle est la gare d'arrivée ? Mairie
```

## 🧠 How it Works

1. **Extraction**: `IDFMNetworkExtractor` fetches CSV-formatted data from IDF Mobilités APIs.
2. **Network Building**: Data is parsed into `Network`, `Stop`, and `Segment` objects.
3. **Shortest Path Computation**:
   - Distance-based: `Dijkstra.dijkstra_dist`
   - Time-based: `Dijkstra.dijkstra_time` (using optional `horaire.csv`)
4. **Interactive Interface**: Either CLI or JavaFX GUI prompts for start/end stops and displays results.

## 📦 Output

- `network.csv`: Generated network of stops and segments.
- `horaire.csv`: Generated schedule information for each segment (if `--time` is provided).

## 📜 Application Metadata

Controlled by `application.properties`:

```properties
app.name=IDFTransportPathFinder
app.version=2024.1.0.0
app.team=Université Paris Team B
```

## 📚 Acknowledgements

- [Île-de-France Mobilités Open Data](https://data.iledefrance-mobilites.fr/)
- JavaFX for GUI
- Inspired by real-world transport planning applications

## 👨‍💻 Authors

- Oumaima Berkani
- Ahmed Benlafqih
- Université de Paris Cité - EIDD, 2025

PS :  - We are still hvaing some issues with the size of the generated horaire csv as it keeps ever growing.
      - time is still not excatly precise as we are suspecting time in the the mm:ss format is being interpretted as ss.


