FROM public.ecr.aws/lambda/python:3.9

# Copy requirements first
COPY requirements.txt .
RUN pip install -r requirements.txt --no-cache-dir

# Copy application code
COPY app/ ${LAMBDA_TASK_ROOT}/app/
COPY coin_model.keras ${LAMBDA_TASK_ROOT}/

# Copy main handler
COPY main.py ${LAMBDA_TASK_ROOT}/

# Set the CMD to your handler
CMD [ "main.lambda_handler" ]